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
        message: "Quiz has no questions",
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

      await transaction.commit();
      transaction = null;

      return res.status(200).json({
        message: "Continuing existing attempt",
        attemptId: activeAttemptId,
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
        OUTPUT INSERTED.AttemptId
        VALUES (
          @QuizId,
          @StudentId,
          GETDATE(),
          0
        )
      `);

    const attemptId = result.recordset[0].AttemptId;

    await transaction.commit();
    transaction = null;

    return res.status(201).json({
      message: "Attempt started",
      attemptId,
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
// POST /:attemptId/submit
// Submit answers and calculate objective score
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
    const { answers } = req.body;

    if (!validId(attemptId) || !Array.isArray(answers)) {
      return res.status(400).json({
        message: "Invalid attempt ID or answers",
      });
    }

    const questionIds = answers.map((answer) => answer?.questionId);

    if (
      answers.some((answer) => !answer || !validId(answer.questionId)) ||
      new Set(questionIds).size !== questionIds.length
    ) {
      return res.status(400).json({
        message: "Invalid or duplicate answers",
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
          A.QuizId
        FROM Attempts A WITH (UPDLOCK, HOLDLOCK)
        INNER JOIN Quizzes Q ON A.QuizId = Q.QuizId
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
        INNER JOIN Enrollments E ON E.CourseId = C.CourseId
        INNER JOIN Users U ON U.UserId = C.InstructorId
        INNER JOIN InstructorProfiles IP ON IP.UserId = U.UserId
        WHERE A.AttemptId = @AttemptId
          AND A.StudentId = @StudentId
          AND A.IsSubmitted = 0
          AND Q.IsPublished = 1
          AND E.StudentId = @StudentId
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

    const quizId = attemptResult.recordset[0].QuizId;

    const questionsResult = await new sql.Request(transaction).input(
      "QuizId",
      sql.Int,
      quizId,
    ).query(`
        SELECT
          QuestionId,
          QuestionType,
          Points
        FROM Questions
        WHERE QuizId = @QuizId
        ORDER BY QuestionOrder
      `);

    const questions = questionsResult.recordset;

    if (questions.length === 0) {
      const error = new Error("Quiz has no questions");
      error.statusCode = 400;
      throw error;
    }

    const answerMap = new Map(
      answers.map((answer) => [answer.questionId, answer]),
    );

    const validQuestionIds = new Set(
      questions.map((question) => question.QuestionId),
    );

    for (const answer of answers) {
      if (!validQuestionIds.has(answer.questionId)) {
        const error = new Error("An answer belongs to another quiz");
        error.statusCode = 400;
        throw error;
      }
    }

    let totalScore = 0;
    let hasPendingEssay = false;

    for (const question of questions) {
      const answer = answerMap.get(question.QuestionId);

      if (question.QuestionType === "Essay") {
        const textAnswer =
          answer && typeof answer.textAnswer === "string"
            ? answer.textAnswer.trim()
            : "";

        if (
          answer &&
          (typeof answer.textAnswer !== "string" ||
            answer.selectedOptionId != null)
        ) {
          const error = new Error("Invalid essay answer");
          error.statusCode = 400;
          throw error;
        }

        const isPending = textAnswer.length > 0;

        if (isPending) {
          hasPendingEssay = true;
        }

        await new sql.Request(transaction)
          .input("AttemptId", sql.Int, attemptId)
          .input("QuestionId", sql.Int, question.QuestionId)
          .input("TextAnswer", sql.NVarChar(sql.MAX), textAnswer || null)
          .input("IsGraded", sql.Bit, !isPending).query(`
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
              NULL,
              @TextAnswer,
              0,
              0,
              @IsGraded,
              GETDATE()
            )
          `);
      } else if (
        question.QuestionType === "MCQ" ||
        question.QuestionType === "TrueFalse"
      ) {
        let selectedOptionId = null;
        let isCorrect = false;
        let pointsEarned = 0;

        if (answer) {
          if (!validId(answer.selectedOptionId) || answer.textAnswer != null) {
            const error = new Error("Invalid selected option");
            error.statusCode = 400;
            throw error;
          }

          const optionResult = await new sql.Request(transaction)
            .input("QuestionId", sql.Int, question.QuestionId)
            .input("OptionId", sql.Int, answer.selectedOptionId).query(`
              SELECT IsCorrect
              FROM Options
              WHERE QuestionId = @QuestionId
                AND OptionId = @OptionId
            `);

          if (optionResult.recordset.length === 0) {
            const error = new Error(
              "Selected option does not belong to this question",
            );
            error.statusCode = 400;
            throw error;
          }

          selectedOptionId = answer.selectedOptionId;
          isCorrect =
            optionResult.recordset[0].IsCorrect === true ||
            optionResult.recordset[0].IsCorrect === 1;

          pointsEarned = isCorrect ? Number(question.Points) : 0;
        }

        totalScore += pointsEarned;

        await new sql.Request(transaction)
          .input("AttemptId", sql.Int, attemptId)
          .input("QuestionId", sql.Int, question.QuestionId)
          .input("OptionId", sql.Int, selectedOptionId)
          .input("IsCorrect", sql.Bit, isCorrect)
          .input("PointsEarned", sql.Decimal(6, 2), pointsEarned).query(`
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
              NULL,
              @IsCorrect,
              @PointsEarned,
              1,
              GETDATE()
            )
          `);
      } else {
        const error = new Error("Unsupported question type");
        error.statusCode = 400;
        throw error;
      }
    }

    const gradingStatus = hasPendingEssay ? "Pending" : "Graded";

    await new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("Score", sql.Decimal(8, 2), totalScore)
      .input("GradingStatus", sql.NVarChar(20), gradingStatus).query(`
        UPDATE Attempts
        SET Score = @Score,
            SubmittedAt = GETDATE(),
            IsSubmitted = 1,
            GradingStatus = @GradingStatus
        WHERE AttemptId = @AttemptId
      `);

    // Log quiz submission
    await logActivity(
      transaction,
      req.user.userId,
      "ATTEMPT_SUBMITTED",
      `Student submitted quiz attempt #${attemptId}`,
      "Attempt",
      attemptId,
    );

    // Objective-only quizzes have an immediately available final grade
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

    await transaction.commit();
    transaction = null;

    const totalResult = await pool.request().input("QuizId", sql.Int, quizId)
      .query(`
        SELECT ISNULL(SUM(Points), 0) AS TotalPoints
        FROM Questions
        WHERE QuizId = @QuizId
      `);

    const totalPoints = Number(totalResult.recordset[0].TotalPoints);

    const passed =
      !hasPendingEssay && totalPoints > 0 && totalScore >= totalPoints * 0.5;

    const quizSettings = await pool.request().input("QuizId", sql.Int, quizId)
      .query(`
        SELECT AllowMultipleAttempts
        FROM Quizzes
        WHERE QuizId = @QuizId
      `);

    const allowMultiple =
      quizSettings.recordset[0].AllowMultipleAttempts === true ||
      quizSettings.recordset[0].AllowMultipleAttempts === 1;

    const attemptsResult = await pool
      .request()
      .input("QuizId", sql.Int, quizId)
      .input("StudentId", sql.Int, req.user.userId).query(`
        SELECT COUNT(*) AS AttemptsUsed
        FROM Attempts
        WHERE QuizId = @QuizId
          AND StudentId = @StudentId
          AND IsSubmitted = 1
      `);

    const attemptsUsed = attemptsResult.recordset[0].AttemptsUsed;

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
        error.statusCode === 400 ? error.message : "Failed to submit quiz",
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
      message: "Failed to get quizzes taken",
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
          SET PointsEarned = @PointsEarned,
              IsGraded = 1,
              GradedAt = GETDATE()
          WHERE AttemptId = @AttemptId
            AND QuestionId = @QuestionId
        `);

      // Recalculate score and remaining essay answers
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
          INNER JOIN Questions QU ON AA.QuestionId = QU.QuestionId
          WHERE AA.AttemptId = @AttemptId
        `);

      const totalScore = Number(summary.recordset[0].TotalScore);
      const pendingEssays = summary.recordset[0].PendingEssays || 0;

      const gradingStatus = pendingEssays === 0 ? "Graded" : "Pending";

      await new sql.Request(transaction)
        .input("AttemptId", sql.Int, attemptId)
        .input("Score", sql.Decimal(8, 2), totalScore)
        .input("GradingStatus", sql.NVarChar(20), gradingStatus).query(`
          UPDATE Attempts
          SET Score = @Score,
              GradingStatus = @GradingStatus
          WHERE AttemptId = @AttemptId
        `);

      // Publish the final grade only after the last essay is graded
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
