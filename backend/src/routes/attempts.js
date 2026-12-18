const express = require("express");
const router = express.Router();
const { sql, poolPromise } = require("../db");

// Approved instructor check
function requireApprovedInstructor(req, res) {
  if (!req.user || req.user.role !== "Instructor") {
    res.status(403).json({
      message: "Only instructors can access this resource",
    });
    return false;
  }

  if (!req.user.isApproved) {
    res.status(403).json({
      message: "Your instructor account is awaiting approval",
    });
    return false;
  }

  return true;
}

// Validate positive IDs
function validId(value) {
  return Number.isSafeInteger(value) && value > 0;
}

// Validate decimal points (up to 2 decimal places)
function validPoints(value) {
  return (
    typeof value === "number" &&
    Number.isFinite(value) &&
    value >= 0 &&
    value <= 9999.99 &&
    Math.abs(value * 100 - Math.round(value * 100)) < 1e-8
  );
}

// Log activity inside transaction
async function logActivity(
  transaction,
  userId,
  activityType,
  description,
  entityType,
  entityId,
) {
  await transaction
    .request()
    .input("ActorUserId", sql.Int, userId)
    .input("ActivityType", sql.NVarChar(50), activityType)
    .input("Description", sql.NVarChar(500), description)
    .input("RelatedEntityType", sql.NVarChar(50), entityType)
    .input("RelatedEntityId", sql.Int, entityId).query(`
      INSERT INTO AdminActivities (
        ActorUserId,
        ActorName,
        ActorRole,
        ActivityType,
        Description,
        RelatedEntityType,
        RelatedEntityId
      )
      SELECT
        UserId,
        FullName,
        Role,
        @ActivityType,
        @Description,
        @RelatedEntityType,
        @RelatedEntityId
      FROM Users
      WHERE UserId = @ActorUserId
    `);
}

// ============================================
// POST /start
// Start or resume a quiz attempt
// ============================================

router.post("/start", async (req, res) => {
  let transaction;

  try {
    if (!req.user || req.user.role !== "Student") {
      return res.status(403).json({
        message: "Only students can start quizzes",
      });
    }

    const { quizId } = req.body;

    if (!validId(quizId)) {
      return res.status(400).json({
        message: "Invalid quiz ID",
      });
    }

    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);

    const quizResult = await new sql.Request(transaction)
      .input("QuizId", sql.Int, quizId)
      .input("StudentId", sql.Int, req.user.userId).query(`
        SELECT
          Q.QuizId,
          Q.DurationMinutes,
          Q.AllowMultipleAttempts,
          ISNULL((
            SELECT SUM(QU.Points)
            FROM Questions QU
            WHERE QU.QuizId = Q.QuizId
          ), 0) AS TotalPoints
        FROM Quizzes Q WITH (UPDLOCK, HOLDLOCK)
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
        INNER JOIN Enrollments E ON E.CourseId = C.CourseId
        INNER JOIN Users U ON U.UserId = C.InstructorId
        INNER JOIN InstructorProfiles IP ON IP.UserId = U.UserId
        WHERE Q.QuizId = @QuizId
          AND Q.IsPublished = 1
          AND E.StudentId = @StudentId
          AND C.IsActive = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
      `);

    if (quizResult.recordset.length === 0) {
      await transaction.rollback();
      transaction = null;

      return res.status(404).json({
        message: "Quiz not found or you are not enrolled",
      });
    }

    const quiz = quizResult.recordset[0];
    const totalPoints = Number(quiz.TotalPoints);

    const allowMultiple =
      quiz.AllowMultipleAttempts === true || quiz.AllowMultipleAttempts === 1;

    if (totalPoints <= 0) {
      await transaction.rollback();
      transaction = null;

      return res.status(400).json({
        message: "Quiz has no questions or valid points",
      });
    }

    const passScore = totalPoints * 0.5;

    const attemptsResult = await new sql.Request(transaction)
      .input("QuizId", sql.Int, quizId)
      .input("StudentId", sql.Int, req.user.userId)
      .input("PassScore", sql.Decimal(8, 2), passScore).query(`
        SELECT
          COUNT(CASE
            WHEN IsSubmitted = 1 THEN 1
          END) AS SubmittedAttempts,

          MAX(CASE
            WHEN IsSubmitted = 1
              AND GradingStatus = 'Graded'
              AND Score >= @PassScore
            THEN 1 ELSE 0
          END) AS HasPassed,

          MAX(CASE
            WHEN IsSubmitted = 1
              AND GradingStatus = 'Pending'
            THEN 1 ELSE 0
          END) AS HasPending,

          MAX(CASE
            WHEN IsViolation = 1
            THEN 1 ELSE 0
          END) AS HasViolation,

          MAX(CASE
            WHEN IsSubmitted = 0 THEN AttemptId
            ELSE NULL
          END) AS ActiveAttemptId

        FROM Attempts WITH (UPDLOCK, HOLDLOCK)
        WHERE QuizId = @QuizId
          AND StudentId = @StudentId
      `);

    const previous = attemptsResult.recordset[0];

    if (previous.HasPending === 1) {
      await transaction.rollback();
      transaction = null;

      return res.status(403).json({
        message: "Your previous attempt is waiting for instructor grading",
        status: "Pending",
      });
    }

    if (previous.HasPassed === 1) {
      await transaction.rollback();
      transaction = null;

      return res.status(403).json({
        message: "You have already passed this quiz",
        status: "Passed",
      });
    }

    // Resume unfinished attempt
    if (previous.ActiveAttemptId !== null) {
      const activeAttemptId = previous.ActiveAttemptId;

      const deadlineResult = await new sql.Request(transaction).input(
        "AttemptId",
        sql.Int,
        activeAttemptId,
      ).query(`
          SELECT
            A.StartedAt,
            DATEADD(
              MINUTE,
              Q.DurationMinutes,
              A.StartedAt
            ) AS Deadline,
            CASE
              WHEN GETDATE() >= DATEADD(
                MINUTE,
                Q.DurationMinutes,
                A.StartedAt
              )
              THEN 1
              ELSE 0
            END AS IsExpired
          FROM Attempts A
          INNER JOIN Quizzes Q ON Q.QuizId = A.QuizId
          WHERE A.AttemptId = @AttemptId
        `);

      const active = deadlineResult.recordset[0];

      await transaction.commit();
      transaction = null;

      if (active.IsExpired === 1) {
        return res.status(409).json({
          message: "Quiz time has expired",
          status: "Expired",
          attemptId: activeAttemptId,
          startedAt: active.StartedAt,
          deadline: active.Deadline,
        });
      }

      return res.status(200).json({
        message: "Continuing existing attempt",
        attemptId: activeAttemptId,
        startedAt: active.StartedAt,
        deadline: active.Deadline,
      });
    }

    // If multiple attempts are disabled, only one submission is allowed
    if (!allowMultiple && previous.SubmittedAttempts >= 1) {
      await transaction.rollback();
      transaction = null;

      return res.status(403).json({
        message: "You have already used your attempt for this quiz",
      });
    }

    const result = await new sql.Request(transaction)
      .input("QuizId", sql.Int, quizId)
      .input("StudentId", sql.Int, req.user.userId).query(`
        INSERT INTO Attempts (
          QuizId,
          StudentId,
          StartedAt,
          IsSubmitted
        )
        OUTPUT
          INSERTED.AttemptId,
          INSERTED.StartedAt
        VALUES (
          @QuizId,
          @StudentId,
          GETDATE(),
          0
        )
      `);

    const attemptId = result.recordset[0].AttemptId;
    const startedAt = result.recordset[0].StartedAt;

    const deadlineResult = await new sql.Request(transaction).input(
      "AttemptId",
      sql.Int,
      attemptId,
    ).query(`
        SELECT DATEADD(
          MINUTE,
          Q.DurationMinutes,
          A.StartedAt
        ) AS Deadline
        FROM Attempts A
        INNER JOIN Quizzes Q ON Q.QuizId = A.QuizId
        WHERE A.AttemptId = @AttemptId
      `);

    const deadline = deadlineResult.recordset[0].Deadline;

    await transaction.commit();
    transaction = null;

    return res.status(201).json({
      message: "Attempt started",
      attemptId,
      startedAt,
      deadline,
    });
  } catch (error) {
    if (transaction) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Start attempt rollback error:", rollbackError.message);
      }
    }

    console.error("Start attempt error:", error.message);

    return res.status(500).json({
      message: "Failed to start quiz attempt",
    });
  }
});

// ============================================
// POST /:attemptId/violation
// Terminate attempt due to anti-cheating violation
// ============================================

router.post("/:attemptId/violation", async (req, res) => {
  let transaction;

  try {
    if (!req.user || req.user.role !== "Student") {
      return res.status(403).json({
        message: "Only students can report quiz violations",
      });
    }

    const attemptId = Number(req.params.attemptId);
    const reason = req.body.reason;

    const allowedReasons = ["APP_BACKGROUND", "APP_CLOSED"];

    if (!validId(attemptId) || !allowedReasons.includes(reason)) {
      return res.status(400).json({
        message: "Invalid attempt ID or violation reason",
      });
    }

    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);

    const attemptResult = await new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("StudentId", sql.Int, req.user.userId).query(`
        SELECT AttemptId
        FROM Attempts WITH (UPDLOCK, HOLDLOCK)
        WHERE AttemptId = @AttemptId
          AND StudentId = @StudentId
          AND IsSubmitted = 0
          AND IsViolation = 0
      `);

    if (attemptResult.recordset.length === 0) {
      await transaction.rollback();
      transaction = null;

      return res.status(404).json({
        message: "Active attempt not found",
      });
    }

    await new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("Reason", sql.NVarChar(200), reason).query(`
        UPDATE Attempts
        SET
          IsViolation = 1,
          ViolationReason = @Reason,
          ViolatedAt = GETDATE(),
          IsSubmitted = 1,
          SubmittedAt = GETDATE(),
          GradingStatus = 'Graded'
        WHERE AttemptId = @AttemptId
          AND IsSubmitted = 0
          AND IsViolation = 0
      `);

    await transaction.commit();
    transaction = null;

    return res.status(200).json({
      message: "Quiz attempt terminated due to violation",
      status: "Violation",
      attemptId,
    });
  } catch (error) {
    if (transaction) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Violation rollback error:", rollbackError.message);
      }
    }

    console.error("Record violation error:", error.message);

    return res.status(500).json({
      message: "Failed to record quiz violation",
    });
  }
});

// ============================================
// POST /:attemptId/answers
// Save or update one answer
// ============================================

router.post("/:attemptId/answers", async (req, res) => {
  let transaction;

  try {
    if (!req.user || req.user.role !== "Student") {
      return res.status(403).json({
        message: "Only students can save answers",
      });
    }

    const attemptId = Number(req.params.attemptId);
    const { questionId, selectedOptionId, textAnswer } = req.body;

    if (!validId(attemptId) || !validId(questionId)) {
      return res.status(400).json({
        message: "Invalid attempt ID or question ID",
      });
    }

    if (selectedOptionId != null && !validId(selectedOptionId)) {
      return res.status(400).json({
        message: "Invalid selected option ID",
      });
    }

    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);

    const attemptResult = await new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("StudentId", sql.Int, req.user.userId).query(`
        SELECT
          A.AttemptId,
          A.QuizId,
          DATEADD(
            MINUTE,
            Q.DurationMinutes,
            A.StartedAt
          ) AS Deadline,
          CASE
            WHEN GETDATE() >= DATEADD(
              MINUTE,
              Q.DurationMinutes,
              A.StartedAt
            )
            THEN 1
            ELSE 0
          END AS IsExpired
        FROM Attempts A WITH (UPDLOCK, HOLDLOCK)
        INNER JOIN Quizzes Q ON Q.QuizId = A.QuizId
        INNER JOIN Courses C ON C.CourseId = Q.CourseId
        INNER JOIN Enrollments E
          ON E.CourseId = C.CourseId
         AND E.StudentId = A.StudentId
        INNER JOIN Users U ON U.UserId = C.InstructorId
        INNER JOIN InstructorProfiles IP ON IP.UserId = U.UserId
        WHERE A.AttemptId = @AttemptId
          AND A.StudentId = @StudentId
          AND A.IsSubmitted = 0
          AND Q.IsPublished = 1
          AND C.IsActive = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
      `);

    if (attemptResult.recordset.length === 0) {
      await transaction.rollback();
      transaction = null;

      return res.status(404).json({
        message: "Attempt not found or already submitted",
      });
    }

    const attempt = attemptResult.recordset[0];

    if (attempt.IsExpired === 1) {
      await transaction.rollback();
      transaction = null;

      return res.status(409).json({
        message: "Quiz time has expired",
        status: "Expired",
        deadline: attempt.Deadline,
      });
    }

    const questionResult = await new sql.Request(transaction)
      .input("QuestionId", sql.Int, questionId)
      .input("QuizId", sql.Int, attempt.QuizId).query(`
        SELECT QuestionId, QuestionType
        FROM Questions
        WHERE QuestionId = @QuestionId
          AND QuizId = @QuizId
      `);

    if (questionResult.recordset.length === 0) {
      const error = new Error("Question does not belong to this quiz");
      error.statusCode = 400;
      throw error;
    }

    const question = questionResult.recordset[0];

    let optionId = null;
    let answerText = null;

    if (question.QuestionType === "Essay") {
      if (
        selectedOptionId != null ||
        (textAnswer != null && typeof textAnswer !== "string")
      ) {
        const error = new Error("Invalid essay answer");
        error.statusCode = 400;
        throw error;
      }

      answerText = textAnswer?.trim() || null;
    } else if (
      question.QuestionType === "MCQ" ||
      question.QuestionType === "TrueFalse"
    ) {
      if (
        textAnswer != null ||
        (selectedOptionId != null && !validId(selectedOptionId))
      ) {
        const error = new Error("Invalid selected option");
        error.statusCode = 400;
        throw error;
      }

      if (selectedOptionId != null) {
        const optionResult = await new sql.Request(transaction)
          .input("QuestionId", sql.Int, questionId)
          .input("OptionId", sql.Int, selectedOptionId).query(`
            SELECT OptionId
            FROM Options
            WHERE QuestionId = @QuestionId
              AND OptionId = @OptionId
          `);

        if (optionResult.recordset.length === 0) {
          const error = new Error("Selected option is invalid");
          error.statusCode = 400;
          throw error;
        }
      }

      optionId = selectedOptionId ?? null;
    } else {
      const error = new Error("Unsupported question type");
      error.statusCode = 400;
      throw error;
    }

    await new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("QuestionId", sql.Int, questionId)
      .input("OptionId", sql.Int, optionId)
      .input("TextAnswer", sql.NVarChar(sql.MAX), answerText).query(`
        UPDATE AttemptAnswers WITH (UPDLOCK, HOLDLOCK)
        SET
          SelectedOptionId = @OptionId,
          TextAnswer = @TextAnswer,
          IsCorrect = 0,
          PointsEarned = 0,
          IsGraded = 0,
          GradedAt = NULL,
          AnsweredAt = GETDATE()
        WHERE AttemptId = @AttemptId
          AND QuestionId = @QuestionId;

        IF @@ROWCOUNT = 0
        BEGIN
          INSERT INTO AttemptAnswers (
            AttemptId,
            QuestionId,
            SelectedOptionId,
            TextAnswer,
            IsCorrect,
            PointsEarned,
            IsGraded,
            AnsweredAt
          )
          VALUES (
            @AttemptId,
            @QuestionId,
            @OptionId,
            @TextAnswer,
            0,
            0,
            0,
            GETDATE()
          );
        END
      `);

    await transaction.commit();
    transaction = null;

    return res.status(200).json({
      message: "Answer saved",
      attemptId,
      questionId,
      saved: true,
    });
  } catch (error) {
    if (transaction) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Autosave rollback error:", rollbackError.message);
      }
    }

    console.error("Autosave error:", error.message);

    return res.status(error.statusCode || 500).json({
      message:
        error.statusCode === 400 ? error.message : "Failed to save answer",
    });
  }
});

// ============================================
// POST /:attemptId/submit
// Submit using server-saved answers only
// ============================================

router.post("/:attemptId/submit", async (req, res) => {
  let transaction;

  try {
    if (!req.user || req.user.role !== "Student") {
      return res.status(403).json({
        message: "Only students can submit quizzes",
      });
    }

    const attemptId = Number(req.params.attemptId);

    if (!validId(attemptId)) {
      return res.status(400).json({
        message: "Invalid attempt ID",
      });
    }

    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);

    const attemptResult = await new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("StudentId", sql.Int, req.user.userId).query(`
        SELECT
          A.AttemptId,
          A.QuizId,
          CASE
            WHEN GETDATE() >= DATEADD(
              MINUTE,
              Q.DurationMinutes,
              A.StartedAt
            )
            THEN 1
            ELSE 0
          END AS IsExpired
        FROM Attempts A WITH (UPDLOCK, HOLDLOCK)
        INNER JOIN Quizzes Q ON Q.QuizId = A.QuizId
        INNER JOIN Courses C ON C.CourseId = Q.CourseId
        INNER JOIN Enrollments E
          ON E.CourseId = C.CourseId
         AND E.StudentId = A.StudentId
        INNER JOIN Users U ON U.UserId = C.InstructorId
        INNER JOIN InstructorProfiles IP ON IP.UserId = U.UserId
        WHERE A.AttemptId = @AttemptId
          AND A.StudentId = @StudentId
          AND A.IsSubmitted = 0
          AND Q.IsPublished = 1
          AND C.IsActive = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
      `);

    if (attemptResult.recordset.length === 0) {
      await transaction.rollback();
      transaction = null;

      return res.status(404).json({
        message: "Attempt not found or already submitted",
      });
    }

    const attempt = attemptResult.recordset[0];
    const quizId = attempt.QuizId;


    // Save answers sent by Android before grading.
    const answers = req.body?.answers;

    if (!Array.isArray(answers)) {
      const error = new Error("Invalid answers payload");
      error.statusCode = 400;
      throw error;
    }

    for (const answer of answers) {
      const { questionId, selectedOptionId, textAnswer } = answer;

      if (!validId(questionId)) {
        const error = new Error("Invalid question ID");
        error.statusCode = 400;
        throw error;
      }

      const questionResult = await new sql.Request(transaction)
        .input("QuestionId", sql.Int, questionId)
        .input("QuizId", sql.Int, quizId).query(`
          SELECT QuestionId, QuestionType
          FROM Questions
          WHERE QuestionId = @QuestionId
            AND QuizId = @QuizId
        `);

      if (questionResult.recordset.length === 0) {
        const error = new Error("Question does not belong to this quiz");
        error.statusCode = 400;
        throw error;
      }

      const question = questionResult.recordset[0];

      let optionId = null;
      let answerText = null;

      if (question.QuestionType === "Essay") {
        if (
          selectedOptionId != null ||
          (textAnswer != null && typeof textAnswer !== "string")
        ) {
          const error = new Error("Invalid essay answer");
          error.statusCode = 400;
          throw error;
        }

        answerText = textAnswer?.trim() || null;
      } else if (
        question.QuestionType === "MCQ" ||
        question.QuestionType === "TrueFalse"
      ) {
        if (
          textAnswer != null ||
          (selectedOptionId != null && !validId(selectedOptionId))
        ) {
          const error = new Error("Invalid selected option");
          error.statusCode = 400;
          throw error;
        }

        if (selectedOptionId != null) {
          const optionResult = await new sql.Request(transaction)
            .input("QuestionId", sql.Int, questionId)
            .input("OptionId", sql.Int, selectedOptionId).query(`
              SELECT OptionId
              FROM Options
              WHERE QuestionId = @QuestionId
                AND OptionId = @OptionId
            `);

          if (optionResult.recordset.length === 0) {
            const error = new Error("Selected option is invalid");
            error.statusCode = 400;
            throw error;
          }
        }

        optionId = selectedOptionId ?? null;
      } else {
        const error = new Error("Unsupported question type");
        error.statusCode = 400;
        throw error;
      }

      await new sql.Request(transaction)
        .input("AttemptId", sql.Int, attemptId)
        .input("QuestionId", sql.Int, questionId)
        .input("OptionId", sql.Int, optionId)
        .input("TextAnswer", sql.NVarChar(sql.MAX), answerText).query(`
          UPDATE AttemptAnswers WITH (UPDLOCK, HOLDLOCK)
          SET
            SelectedOptionId = @OptionId,
            TextAnswer = @TextAnswer,
            IsCorrect = 0,
            PointsEarned = 0,
            IsGraded = 0,
            GradedAt = NULL,
            AnsweredAt = GETDATE()
          WHERE AttemptId = @AttemptId
            AND QuestionId = @QuestionId;

          IF @@ROWCOUNT = 0
          BEGIN
            INSERT INTO AttemptAnswers (
              AttemptId,
              QuestionId,
              SelectedOptionId,
              TextAnswer,
              IsCorrect,
              PointsEarned,
              IsGraded,
              AnsweredAt
            )
            VALUES (
              @AttemptId,
              @QuestionId,
              @OptionId,
              @TextAnswer,
              0,
              0,
              0,
              GETDATE()
            );
          END
        `);
    }

    // Insert unanswered questions as blank answers.
    // Existing autosaved answers are preserved.
    await new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("QuizId", sql.Int, quizId).query(`
        INSERT INTO AttemptAnswers (
          AttemptId,
          QuestionId,
          SelectedOptionId,
          TextAnswer,
          IsCorrect,
          PointsEarned,
          IsGraded,
          AnsweredAt
        )
        SELECT
          @AttemptId,
          Q.QuestionId,
          NULL,
          NULL,
          0,
          0,
          1,
          GETDATE()
        FROM Questions Q
        WHERE Q.QuizId = @QuizId
          AND NOT EXISTS (
            SELECT 1
            FROM AttemptAnswers AA WITH (UPDLOCK, HOLDLOCK)
            WHERE AA.AttemptId = @AttemptId
              AND AA.QuestionId = Q.QuestionId
          )
      `);

    // Validate saved answers before grading.
    const invalidAnswers = await new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("QuizId", sql.Int, quizId).query(`
        SELECT TOP 1 AA.QuestionId
        FROM AttemptAnswers AA
        LEFT JOIN Questions Q
          ON Q.QuestionId = AA.QuestionId
         AND Q.QuizId = @QuizId
        LEFT JOIN Options O
          ON O.OptionId = AA.SelectedOptionId
         AND O.QuestionId = AA.QuestionId
        WHERE AA.AttemptId = @AttemptId
          AND (
            Q.QuestionId IS NULL

            OR (
              Q.QuestionType = 'Essay'
              AND AA.SelectedOptionId IS NOT NULL
            )

            OR (
              Q.QuestionType IN ('MCQ', 'TrueFalse')
              AND AA.TextAnswer IS NOT NULL
            )

            OR (
              Q.QuestionType IN ('MCQ', 'TrueFalse')
              AND AA.SelectedOptionId IS NOT NULL
              AND O.OptionId IS NULL
            )

            OR Q.QuestionType NOT IN (
              'Essay',
              'MCQ',
              'TrueFalse'
            )
          )
      `);

    if (invalidAnswers.recordset.length > 0) {
      const error = new Error("Invalid saved answer data");
      error.statusCode = 400;
      throw error;
    }

    // Grade objective questions on the server.
    // Non-empty essays remain pending for instructor grading.
    await new sql.Request(transaction).input("AttemptId", sql.Int, attemptId)
      .query(`
        UPDATE AA
        SET
          IsCorrect = CASE
            WHEN Q.QuestionType IN ('MCQ', 'TrueFalse')
              AND O.IsCorrect = 1
            THEN 1
            ELSE 0
          END,

          PointsEarned = CASE
            WHEN Q.QuestionType IN ('MCQ', 'TrueFalse')
              AND O.IsCorrect = 1
            THEN Q.Points
            ELSE 0
          END,

          IsGraded = CASE
            WHEN Q.QuestionType = 'Essay'
              AND NULLIF(
                LTRIM(RTRIM(AA.TextAnswer)),
                ''
              ) IS NOT NULL
            THEN 0
            ELSE 1
          END,

          GradedAt = CASE
            WHEN Q.QuestionType = 'Essay'
              AND NULLIF(
                LTRIM(RTRIM(AA.TextAnswer)),
                ''
              ) IS NOT NULL
            THEN NULL
            ELSE GETDATE()
          END

        FROM AttemptAnswers AA
        INNER JOIN Questions Q
          ON Q.QuestionId = AA.QuestionId
        LEFT JOIN Options O
          ON O.OptionId = AA.SelectedOptionId
         AND O.QuestionId = AA.QuestionId

        WHERE AA.AttemptId = @AttemptId
      `);

    // Calculate score and pending essays.
    const summaryResult = await new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("QuizId", sql.Int, quizId).query(`
        SELECT
          ISNULL(SUM(AA.PointsEarned), 0) AS TotalScore,

          ISNULL(SUM(CASE
            WHEN Q.QuestionType = 'Essay'
              AND AA.IsGraded = 0
            THEN 1
            ELSE 0
          END), 0) AS PendingEssays,

          ISNULL(SUM(Q.Points), 0) AS TotalPoints

        FROM Questions Q
        INNER JOIN AttemptAnswers AA
          ON AA.QuestionId = Q.QuestionId
         AND AA.AttemptId = @AttemptId

        WHERE Q.QuizId = @QuizId
      `);

    const summary = summaryResult.recordset[0];

    const totalScore = Number(summary.TotalScore);
    const totalPoints = Number(summary.TotalPoints);
    const pendingEssays = Number(summary.PendingEssays);

    if (totalPoints <= 0) {
      const error = new Error("Quiz has no valid points");
      error.statusCode = 400;
      throw error;
    }

    const hasPendingEssay = pendingEssays > 0;
    const gradingStatus = hasPendingEssay ? "Pending" : "Graded";

    // Close the attempt.
    const updateResult = await new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("Score", sql.Decimal(8, 2), totalScore)
      .input("GradingStatus", sql.NVarChar(20), gradingStatus).query(`
        UPDATE Attempts
        SET
          Score = @Score,
          SubmittedAt = GETDATE(),
          IsSubmitted = 1,
          GradingStatus = @GradingStatus
        WHERE AttemptId = @AttemptId
          AND IsSubmitted = 0;

        SELECT @@ROWCOUNT AS UpdatedRows;
      `);

    if (Number(updateResult.recordset[0].UpdatedRows) !== 1) {
      const error = new Error("Attempt could not be submitted");
      error.statusCode = 409;
      throw error;
    }

    await logActivity(
      transaction,
      req.user.userId,
      "ATTEMPT_SUBMITTED",
      `Student submitted quiz attempt #${attemptId}`,
      "Attempt",
      attemptId,
    );

    const passed = !hasPendingEssay && totalScore >= totalPoints * 0.5;

    if (!hasPendingEssay) {
      await logActivity(
        transaction,
        req.user.userId,
        "GRADE_PUBLISHED",
        `Final grade published for attempt #${attemptId}. Score: ${totalScore}`,
        "Attempt",
        attemptId,
      );
    }

    // Read attempt settings before commit.
    const settingsResult = await new sql.Request(transaction)
      .input("QuizId", sql.Int, quizId)
      .input("StudentId", sql.Int, req.user.userId).query(`
        SELECT
          Q.AllowMultipleAttempts,
          (
            SELECT COUNT(*)
            FROM Attempts A
            WHERE A.QuizId = Q.QuizId
              AND A.StudentId = @StudentId
              AND A.IsSubmitted = 1
          ) AS AttemptsUsed
        FROM Quizzes Q
        WHERE Q.QuizId = @QuizId
      `);

    const settings = settingsResult.recordset[0];

    const allowMultiple =
      settings.AllowMultipleAttempts === true ||
      settings.AllowMultipleAttempts === 1;

    const attemptsUsed = Number(settings.AttemptsUsed);

    await transaction.commit();
    transaction = null;

    return res.status(200).json({
      message: "Quiz submitted",
      status: hasPendingEssay ? "Pending" : passed ? "Passed" : "Failed",

      attemptsRemaining: allowMultiple ? null : Math.max(0, 1 - attemptsUsed),

      ...(hasPendingEssay
        ? {}
        : {
            score: totalScore,
            totalPoints,
            passed,
          }),
    });
  } catch (error) {
    if (transaction) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Submit rollback error:", rollbackError.message);
      }
    }

    console.error("Submit attempt error:", error.message);

    return res.status(error.statusCode || 500).json({
      message:
        error.statusCode === 400
          ? error.message
          : error.statusCode === 409
            ? error.message
            : "Failed to submit quiz",
    });
  }
});


// ============================================
// GET /student/quiz/:quizId/active-attempt
// Restore active attempt and saved answers
// ============================================

router.get("/student/quiz/:quizId/active-attempt", async (req, res) => {
  try {
    if (!req.user || req.user.role !== "Student") {
      return res.status(403).json({
        message: "Only students can restore quiz attempts",
      });
    }

    const quizId = Number(req.params.quizId);

    if (!validId(quizId)) {
      return res.status(400).json({
        message: "Invalid quiz ID",
      });
    }

    const pool = await poolPromise;

    const attemptResult = await pool
      .request()
      .input("QuizId", sql.Int, quizId)
      .input("StudentId", sql.Int, req.user.userId)
      .query(`
        SELECT TOP 1
          A.AttemptId,
          A.QuizId,
          A.StartedAt,
          DATEADD(
            MINUTE,
            Q.DurationMinutes,
            A.StartedAt
          ) AS Deadline,
          CASE
            WHEN GETDATE() >= DATEADD(
              MINUTE,
              Q.DurationMinutes,
              A.StartedAt
            )
            THEN 1
            ELSE 0
          END AS IsExpired
        FROM Attempts A
        INNER JOIN Quizzes Q ON Q.QuizId = A.QuizId
        INNER JOIN Courses C ON C.CourseId = Q.CourseId
        INNER JOIN Enrollments E
          ON E.CourseId = C.CourseId
         AND E.StudentId = A.StudentId
        INNER JOIN Users U ON U.UserId = C.InstructorId
        INNER JOIN InstructorProfiles IP ON IP.UserId = U.UserId
        WHERE A.QuizId = @QuizId
          AND A.StudentId = @StudentId
          AND A.IsSubmitted = 0
          AND Q.IsPublished = 1
          AND C.IsActive = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
        ORDER BY A.StartedAt DESC
      `);

    if (attemptResult.recordset.length === 0) {
      return res.status(404).json({
        message: "No active attempt found",
        status: "NotFound",
      });
    }

    const attempt = attemptResult.recordset[0];

    if (attempt.IsExpired === 1) {
      return res.status(409).json({
        message: "Quiz time has expired",
        status: "Expired",
        attemptId: attempt.AttemptId,
        startedAt: attempt.StartedAt,
        deadline: attempt.Deadline,
      });
    }

    const answersResult = await pool
      .request()
      .input("AttemptId", sql.Int, attempt.AttemptId)
      .query(`
        SELECT
          AA.QuestionId,
          AA.SelectedOptionId,
          AA.TextAnswer,
          AA.AnsweredAt
        FROM AttemptAnswers AA
        WHERE AA.AttemptId = @AttemptId
        ORDER BY AA.QuestionId
      `);

    return res.status(200).json({
      message: "Active attempt restored",
      status: "Active",
      attemptId: attempt.AttemptId,
      quizId: attempt.QuizId,
      startedAt: attempt.StartedAt,
      deadline: attempt.Deadline,
      answers: answersResult.recordset,
    });
  } catch (error) {
    console.error("Restore attempt error:", error.message);

    return res.status(500).json({
      message: "Failed to restore quiz attempt",
    });
  }
});


// ============================================
// GET /student/quizzes-taken
// ============================================

router.get("/student/quizzes-taken", async (req, res) => {
  try {
    if (!req.user || req.user.role !== "Student") {
      return res.status(403).json({
        message: "Only students can view this count",
      });
    }

    const pool = await poolPromise;

    const result = await pool
      .request()
      .input("StudentId", sql.Int, req.user.userId).query(`
        SELECT COUNT(DISTINCT QuizId) AS QuizzesTaken
        FROM Attempts
        WHERE StudentId = @StudentId
          AND IsSubmitted = 1
      `);

    return res.json({
      quizzesTaken: result.recordset[0].QuizzesTaken,
    });
  } catch (error) {
    console.error("Get quizzes taken error:", error.message);

    return res.status(500).json({
      message: "Failed to get student quizzes taken",
    });
  }
});

// ============================================
// GET /student/my-results
// ============================================

router.get("/student/my-results", async (req, res) => {
  try {
    if (!req.user || req.user.role !== "Student") {
      return res.status(403).json({
        message: "Only students can view their results",
      });
    }

    const pool = await poolPromise;

    const result = await pool
      .request()
      .input("StudentId", sql.Int, req.user.userId).query(`
        SELECT
          A.AttemptId,
          Q.QuizId,
          Q.Title,
          C.CourseName,

          CASE
            WHEN A.GradingStatus = 'Pending' THEN NULL
            ELSE A.Score
          END AS Score,

          ISNULL((
            SELECT SUM(QU.Points)
            FROM Questions QU
            WHERE QU.QuizId = Q.QuizId
          ), 0) AS TotalPoints,

          A.GradingStatus,
          A.IsViolation,
          A.ViolationReason,
          A.StartedAt,
          A.SubmittedAt

        FROM Attempts A
        INNER JOIN Quizzes Q ON A.QuizId = Q.QuizId
        INNER JOIN Courses C ON Q.CourseId = C.CourseId

        WHERE A.StudentId = @StudentId
          AND A.IsSubmitted = 1

        ORDER BY A.StartedAt DESC
      `);

    return res.json({
      results: result.recordset,
    });
  } catch (error) {
    console.error("Get student results error:", error.message);

    return res.status(500).json({
      message: "Failed to get student results",
    });
  }
});

// ============================================
// GET /instructor/my-results
// ============================================

router.get("/instructor/my-results", async (req, res) => {
  try {
    if (!requireApprovedInstructor(req, res)) return;

    const pool = await poolPromise;

    const result = await pool
      .request()
      .input("InstructorId", sql.Int, req.user.userId).query(`
        SELECT
          A.AttemptId,
          Q.QuizId,
          Q.Title,
          C.CourseName,
          A.StudentId,
          U.FullName AS StudentName,

          CASE
            WHEN A.GradingStatus = 'Pending' THEN NULL
            ELSE A.Score
          END AS Score,

          A.GradingStatus,
          A.StartedAt,
          A.SubmittedAt

        FROM Attempts A
        INNER JOIN Quizzes Q ON A.QuizId = Q.QuizId
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
        INNER JOIN Users U ON A.StudentId = U.UserId

        WHERE C.InstructorId = @InstructorId
          AND A.IsSubmitted = 1
          AND A.IsViolation = 0

        ORDER BY A.SubmittedAt DESC
      `);

    return res.json({
      results: result.recordset,
    });
  } catch (error) {
    console.error("Get instructor results error:", error.message);

    return res.status(500).json({
      message: "Failed to get instructor results",
    });
  }
});

// ============================================
// GET /instructor/course/:courseId/progress
// ============================================

router.get("/instructor/course/:courseId/progress", async (req, res) => {
  try {
    if (!requireApprovedInstructor(req, res)) return;

    const courseId = Number(req.params.courseId);

    if (!validId(courseId)) {
      return res.status(400).json({
        message: "Invalid course ID",
      });
    }

    const pool = await poolPromise;

    const courseResult = await pool
      .request()
      .input("CourseId", sql.Int, courseId)
      .input("InstructorId", sql.Int, req.user.userId).query(`
        SELECT CourseId, CourseName
        FROM Courses
        WHERE CourseId = @CourseId
          AND InstructorId = @InstructorId
      `);

    if (courseResult.recordset.length === 0) {
      return res.status(404).json({
        message: "Course not found",
      });
    }

    const result = await pool.request().input("CourseId", sql.Int, courseId)
      .query(`
        WITH EnrolledStudents AS (
          SELECT
            E.StudentId,
            U.FullName AS StudentName
          FROM Enrollments E
          INNER JOIN Users U ON U.UserId = E.StudentId
          WHERE E.CourseId = @CourseId
        ),
        StudentProgress AS (
          SELECT
            ES.StudentId,
            ES.StudentName,
            COUNT(A.AttemptId) AS TotalAttempts,

            SUM(CASE
              WHEN A.IsSubmitted = 1 THEN 1
              ELSE 0
            END) AS SubmittedAttempts,

            MAX(CASE
              WHEN A.AttemptId IS NOT NULL THEN 1
              ELSE 0
            END) AS HasStarted,

            MAX(CASE
              WHEN A.IsSubmitted = 1 THEN 1
              ELSE 0
            END) AS HasSubmitted

          FROM EnrolledStudents ES
          LEFT JOIN Quizzes Q ON Q.CourseId = @CourseId
          LEFT JOIN Attempts A
            ON A.QuizId = Q.QuizId
            AND A.StudentId = ES.StudentId

          GROUP BY ES.StudentId, ES.StudentName
        )
        SELECT *
        FROM StudentProgress
        ORDER BY StudentName
      `);

    const students = result.recordset;

    return res.json({
      course: courseResult.recordset[0],
      summary: {
        enrolledStudents: students.length,
        startedStudents: students.filter((student) => student.HasStarted === 1)
          .length,
        submittedStudents: students.filter(
          (student) => student.HasSubmitted === 1,
        ).length,
      },
      students,
    });
  } catch (error) {
    console.error("Get course progress error:", error.message);

    return res.status(500).json({
      message: "Failed to get course progress",
    });
  }
});

// ============================================
// GET /instructor/pending-essays
// ============================================

router.get("/instructor/pending-essays", async (req, res) => {
  try {
    if (!requireApprovedInstructor(req, res)) return;

    const pool = await poolPromise;

    const result = await pool
      .request()
      .input("InstructorId", sql.Int, req.user.userId).query(`
        SELECT
          AA.AttemptId,
          AA.QuestionId,
          Q.QuizId,
          Q.Title AS QuizTitle,
          C.CourseName,
          A.StudentId,
          U.FullName AS StudentName,
          QU.QuestionText,
          QU.Points AS MaxPoints,
          AA.TextAnswer,
          AA.AnsweredAt

        FROM AttemptAnswers AA
        INNER JOIN Attempts A ON AA.AttemptId = A.AttemptId
        INNER JOIN Questions QU ON AA.QuestionId = QU.QuestionId
        INNER JOIN Quizzes Q ON A.QuizId = Q.QuizId
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
        INNER JOIN Users U ON A.StudentId = U.UserId

        WHERE C.InstructorId = @InstructorId
          AND A.IsSubmitted = 1
          AND QU.QuestionType = 'Essay'
          AND AA.IsGraded = 0

        ORDER BY AA.AnsweredAt ASC
      `);

    return res.json({
      answers: result.recordset,
    });
  } catch (error) {
    console.error("Get pending essays error:", error.message);

    return res.status(500).json({
      message: "Failed to get pending essay answers",
    });
  }
});

// ============================================
// GET /instructor/quiz/:quizId/essay-submissions
// ============================================

router.get("/instructor/quiz/:quizId/essay-submissions", async (req, res) => {
  try {
    if (!requireApprovedInstructor(req, res)) return;

    const quizId = Number(req.params.quizId);

    if (!validId(quizId)) {
      return res.status(400).json({
        message: "Invalid quiz ID",
      });
    }

    const pool = await poolPromise;

    const result = await pool
      .request()
      .input("QuizId", sql.Int, quizId)
      .input("InstructorId", sql.Int, req.user.userId).query(`
          SELECT
            A.AttemptId,
            Q.QuizId,
            Q.Title AS QuizTitle,
            C.CourseName,
            A.StudentId,
            U.FullName AS StudentName,
            A.SubmittedAt,

            SUM(CASE
              WHEN AA.IsGraded = 0 THEN 1
              ELSE 0
            END) AS PendingEssays,

            CASE
              WHEN SUM(CASE
                WHEN AA.IsGraded = 0 THEN 1
                ELSE 0
              END) = 0
              THEN 'Graded'
              ELSE 'Pending'
            END AS GradingStatus

          FROM Attempts A
          INNER JOIN Quizzes Q ON A.QuizId = Q.QuizId
          INNER JOIN Courses C ON Q.CourseId = C.CourseId
          INNER JOIN Users U ON A.StudentId = U.UserId
          INNER JOIN AttemptAnswers AA ON A.AttemptId = AA.AttemptId
          INNER JOIN Questions QU ON AA.QuestionId = QU.QuestionId

          WHERE Q.QuizId = @QuizId
            AND C.InstructorId = @InstructorId
            AND A.IsSubmitted = 1
            AND QU.QuestionType = 'Essay'

          GROUP BY
            A.AttemptId,
            Q.QuizId,
            Q.Title,
            C.CourseName,
            A.StudentId,
            U.FullName,
            A.SubmittedAt

          ORDER BY A.SubmittedAt DESC
        `);

    return res.json({
      submissions: result.recordset,
    });
  } catch (error) {
    console.error("Get essay submissions error:", error.message);

    return res.status(500).json({
      message: "Failed to get essay submissions",
    });
  }
});

// ============================================
// GET /instructor/attempts/:attemptId/essay-answers
// ============================================

router.get(
  "/instructor/attempts/:attemptId/essay-answers",
  async (req, res) => {
    try {
      if (!requireApprovedInstructor(req, res)) return;

      const attemptId = Number(req.params.attemptId);

      if (!validId(attemptId)) {
        return res.status(400).json({
          message: "Invalid attempt ID",
        });
      }

      const pool = await poolPromise;

      const result = await pool
        .request()
        .input("AttemptId", sql.Int, attemptId)
        .input("InstructorId", sql.Int, req.user.userId).query(`
          SELECT
            A.AttemptId,
            Q.QuizId,
            Q.Title AS QuizTitle,
            C.CourseName,
            A.StudentId,
            U.FullName AS StudentName,
            A.SubmittedAt,
            AA.QuestionId,
            QU.QuestionText,
            QU.Points AS MaxPoints,
            AA.TextAnswer,
            AA.AnsweredAt,
            AA.IsGraded,
            AA.PointsEarned,
            AA.GradedAt

          FROM Attempts A
          INNER JOIN Quizzes Q ON A.QuizId = Q.QuizId
          INNER JOIN Courses C ON Q.CourseId = C.CourseId
          INNER JOIN Users U ON A.StudentId = U.UserId
          INNER JOIN AttemptAnswers AA ON A.AttemptId = AA.AttemptId
          INNER JOIN Questions QU ON AA.QuestionId = QU.QuestionId

          WHERE A.AttemptId = @AttemptId
            AND C.InstructorId = @InstructorId
            AND A.IsSubmitted = 1
            AND QU.QuestionType = 'Essay'

          ORDER BY QU.QuestionOrder
        `);

      if (result.recordset.length === 0) {
        return res.status(404).json({
          message: "Essay answers not found",
        });
      }

      return res.json({
        answers: result.recordset,
      });
    } catch (error) {
      console.error("Get essay answers error:", error.message);

      return res.status(500).json({
        message: "Failed to get essay answers",
      });
    }
  },
);

// ============================================
// POST /instructor/attempts/:attemptId/questions/:questionId/grade
// Grade one essay answer
// ============================================

router.post(
  "/instructor/attempts/:attemptId/questions/:questionId/grade",
  async (req, res) => {
    let transaction;

    try {
      if (!requireApprovedInstructor(req, res)) return;

      const attemptId = Number(req.params.attemptId);
      const questionId = Number(req.params.questionId);
      const pointsEarned = req.body.pointsEarned;

      if (
        !validId(attemptId) ||
        !validId(questionId) ||
        !validPoints(pointsEarned)
      ) {
        return res.status(400).json({
          message: "Invalid grading data",
        });
      }

      const pool = await poolPromise;

      transaction = new sql.Transaction(pool);
      await transaction.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);

      const answerResult = await new sql.Request(transaction)
        .input("AttemptId", sql.Int, attemptId)
        .input("QuestionId", sql.Int, questionId)
        .input("InstructorId", sql.Int, req.user.userId).query(`
          SELECT
            AA.IsGraded,
            QU.Points
          FROM AttemptAnswers AA WITH (UPDLOCK, HOLDLOCK)
          INNER JOIN Attempts A ON AA.AttemptId = A.AttemptId
          INNER JOIN Questions QU ON AA.QuestionId = QU.QuestionId
          INNER JOIN Quizzes Q ON A.QuizId = Q.QuizId
          INNER JOIN Courses C ON Q.CourseId = C.CourseId

          WHERE AA.AttemptId = @AttemptId
            AND AA.QuestionId = @QuestionId
            AND A.IsSubmitted = 1
            AND QU.QuestionType = 'Essay'
            AND C.InstructorId = @InstructorId
        `);

      if (answerResult.recordset.length === 0) {
        await transaction.rollback();
        transaction = null;

        return res.status(404).json({
          message: "Essay answer not found",
        });
      }

      const answer = answerResult.recordset[0];
      const maxPoints = Number(answer.Points);

      if (answer.IsGraded) {
        await transaction.rollback();
        transaction = null;

        return res.status(409).json({
          message: "This essay answer has already been graded",
        });
      }

      if (pointsEarned > maxPoints) {
        await transaction.rollback();
        transaction = null;

        return res.status(400).json({
          message: `Maximum points for this question is ${maxPoints}`,
        });
      }

      await new sql.Request(transaction)
        .input("AttemptId", sql.Int, attemptId)
        .input("QuestionId", sql.Int, questionId)
        .input("PointsEarned", sql.Decimal(6, 2), pointsEarned).query(`
          UPDATE AttemptAnswers
          SET
            PointsEarned = @PointsEarned,
            IsGraded = 1,
            GradedAt = GETDATE()
          WHERE AttemptId = @AttemptId
            AND QuestionId = @QuestionId
        `);

      // Recalculate score and remaining essay answers.
      const summary = await new sql.Request(transaction).input(
        "AttemptId",
        sql.Int,
        attemptId,
      ).query(`
          SELECT
            ISNULL(SUM(AA.PointsEarned), 0) AS TotalScore,

            SUM(CASE
              WHEN QU.QuestionType = 'Essay'
                AND AA.IsGraded = 0
              THEN 1
              ELSE 0
            END) AS PendingEssays

          FROM AttemptAnswers AA
          INNER JOIN Questions QU
            ON AA.QuestionId = QU.QuestionId

          WHERE AA.AttemptId = @AttemptId
        `);

      const totalScore = Number(summary.recordset[0].TotalScore);
      const pendingEssays = Number(summary.recordset[0].PendingEssays) || 0;

      const gradingStatus = pendingEssays === 0 ? "Graded" : "Pending";

      await new sql.Request(transaction)
        .input("AttemptId", sql.Int, attemptId)
        .input("Score", sql.Decimal(8, 2), totalScore)
        .input("GradingStatus", sql.NVarChar(20), gradingStatus).query(`
          UPDATE Attempts
          SET
            Score = @Score,
            GradingStatus = @GradingStatus
          WHERE AttemptId = @AttemptId
        `);

      if (pendingEssays === 0) {
        await logActivity(
          transaction,
          req.user.userId,
          "GRADE_PUBLISHED",
          `Final grade published for attempt #${attemptId}. Score: ${totalScore}`,
          "Attempt",
          attemptId,
        );
      }

      await transaction.commit();
      transaction = null;

      return res.status(200).json({
        message: "Essay answer graded successfully",
        score: totalScore,
        gradingStatus,
        pendingEssays,
      });
    } catch (error) {
      if (transaction) {
        try {
          await transaction.rollback();
        } catch (rollbackError) {
          console.error("Grade rollback error:", rollbackError.message);
        }
      }

      console.error("Grade essay error:", error.message);

      return res.status(500).json({
        message: "Failed to grade essay answer",
      });
    }
  },
);

module.exports = router;
