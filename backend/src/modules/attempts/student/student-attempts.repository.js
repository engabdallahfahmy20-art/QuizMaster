const AttemptsRepository = require("../attempts.repository");
const { sql } = require("../../../config/database");

class StudentAttemptsRepository extends AttemptsRepository {
  constructor(answersRepository, violationsRepository) {
    super();
    this.answersRepository = answersRepository;
    this.violationsRepository = violationsRepository;
  }

  async start(quizId, studentId) {
    const pool = await this.getPool();
    const transaction = new sql.Transaction(pool);

    try {
      await transaction.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);

      const quizResult = await new sql.Request(transaction)
        .input("QuizId", sql.Int, quizId)
        .input("StudentId", sql.Int, studentId).query(`
          SELECT
            Q.QuizId,
            Q.DurationMinutes,
            Q.AllowMultipleAttempts,
            ISNULL((
              SELECT SUM(Points)
              FROM Questions
              WHERE QuizId = Q.QuizId
            ), 0) AS TotalPoints
          FROM Quizzes Q WITH (UPDLOCK, HOLDLOCK)
          INNER JOIN Courses C ON C.CourseId = Q.CourseId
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

      if (!quizResult.recordset.length) {
        await transaction.rollback();
        return {
          status: "NOT_FOUND",
          message: "Quiz not found or you are not enrolled",
        };
      }

      const quiz = quizResult.recordset[0];
      const totalPoints = Number(quiz.TotalPoints);

      if (totalPoints <= 0) {
        await transaction.rollback();
        return {
          status: "INVALID",
          message: "Quiz has no questions or valid points",
        };
      }

      const previousResult = await new sql.Request(transaction)
        .input("QuizId", sql.Int, quizId)
        .input("StudentId", sql.Int, studentId)
        .input("PassScore", sql.Decimal(8, 2), totalPoints * 0.5).query(`
          SELECT
            COUNT(CASE WHEN IsSubmitted = 1 THEN 1 END)
              AS SubmittedAttempts,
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
            END) AS ActiveAttemptId
          FROM Attempts WITH (UPDLOCK, HOLDLOCK)
          WHERE QuizId = @QuizId
            AND StudentId = @StudentId
        `);

      const previous = previousResult.recordset[0];

      if (previous.HasPending === 1) {
        await transaction.rollback();
        return {
          status: "FORBIDDEN",
          message: "Your previous attempt is waiting for instructor grading",
          data: { status: "Pending" },
        };
      }

      if (previous.HasPassed === 1) {
        await transaction.rollback();
        return {
          status: "FORBIDDEN",
          message: "You have already passed this quiz",
          data: { status: "Passed" },
        };
      }

      if (previous.ActiveAttemptId != null) {
        const activeId = previous.ActiveAttemptId;

        const deadlineResult = await new sql.Request(transaction).input(
          "AttemptId",
          sql.Int,
          activeId,
        ).query(`
          SELECT
            A.StartedAt,
            DATEADD(MINUTE, Q.DurationMinutes, A.StartedAt)
              AS Deadline,
            CASE WHEN GETDATE() >= DATEADD(
              MINUTE, Q.DurationMinutes, A.StartedAt
            ) THEN 1 ELSE 0 END AS IsExpired
          FROM Attempts A
          INNER JOIN Quizzes Q ON Q.QuizId = A.QuizId
          WHERE A.AttemptId = @AttemptId
        `);

        const active = deadlineResult.recordset[0];

        await transaction.commit();

        if (active.IsExpired === 1) {
          return {
            status: "CONFLICT",
            message: "Quiz time has expired",
            data: {
              status: "Expired",
              attemptId: activeId,
              startedAt: active.StartedAt,
              deadline: active.Deadline,
            },
          };
        }

        return {
          status: "CONTINUED",
          data: {
            message: "Continuing existing attempt",
            attemptId: activeId,
            startedAt: active.StartedAt,
            deadline: active.Deadline,
          },
        };
      }

      const allowMultiple =
        quiz.AllowMultipleAttempts === true || quiz.AllowMultipleAttempts === 1;

      if (!allowMultiple && previous.SubmittedAttempts >= 1) {
        await transaction.rollback();
        return {
          status: "FORBIDDEN",
          message: "You have already used your attempt for this quiz",
        };
      }

      const insertResult = await new sql.Request(transaction)
        .input("QuizId", sql.Int, quizId)
        .input("StudentId", sql.Int, studentId).query(`
          INSERT INTO Attempts (
            QuizId, StudentId, StartedAt, IsSubmitted
          )
          OUTPUT INSERTED.AttemptId, INSERTED.StartedAt
          VALUES (
            @QuizId, @StudentId, GETDATE(), 0
          )
        `);

      const attempt = insertResult.recordset[0];

      const deadlineResult = await new sql.Request(transaction).input(
        "AttemptId",
        sql.Int,
        attempt.AttemptId,
      ).query(`
        SELECT DATEADD(
          MINUTE, Q.DurationMinutes, A.StartedAt
        ) AS Deadline
        FROM Attempts A
        INNER JOIN Quizzes Q ON Q.QuizId = A.QuizId
        WHERE A.AttemptId = @AttemptId
      `);

      await transaction.commit();

      return {
        status: "CREATED",
        data: {
          message: "Attempt started",
          attemptId: attempt.AttemptId,
          startedAt: attempt.StartedAt,
          deadline: deadlineResult.recordset[0].Deadline,
        },
      };
    } catch (error) {
      await this.rollback(transaction);
      throw error;
    }
  }

  async saveAnswer(attemptId, studentId, answer) {
    const pool = await this.getPool();
    const transaction = new sql.Transaction(pool);

    try {
      await transaction.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);

      const attemptResult = await this.getActiveAttemptForSubmission(
        transaction,
        attemptId,
        studentId,
      );

      if (!attemptResult) {
        await transaction.rollback();
        return {
          status: "NOT_FOUND",
          message: "Attempt not found or already submitted",
        };
      }

      if (attemptResult.IsExpired === 1) {
        await transaction.rollback();
        return {
          status: "CONFLICT",
          message: "Quiz time has expired",
          data: {
            status: "Expired",
            deadline: attemptResult.Deadline,
          },
        };
      }

      const questionResult = await new sql.Request(transaction)
        .input("QuestionId", sql.Int, answer.questionId)
        .input("QuizId", sql.Int, attemptResult.QuizId).query(`
          SELECT QuestionId, QuestionType
          FROM Questions
          WHERE QuestionId = @QuestionId
            AND QuizId = @QuizId
        `);

      if (!questionResult.recordset.length) {
        await transaction.rollback();
        return {
          status: "INVALID",
          message: "Question does not belong to this quiz",
        };
      }

      const question = questionResult.recordset[0];
      let optionId = null;
      let textAnswer = null;

      if (question.QuestionType === "Essay") {
        if (answer.selectedOptionId != null) {
          await transaction.rollback();
          return {
            status: "INVALID",
            message: "Invalid essay answer",
          };
        }

        textAnswer = answer.textAnswer?.trim() || null;
      } else if (
        question.QuestionType === "MCQ" ||
        question.QuestionType === "TrueFalse"
      ) {
        if (answer.textAnswer != null) {
          await transaction.rollback();
          return {
            status: "INVALID",
            message: "Invalid selected option",
          };
        }

        if (answer.selectedOptionId != null) {
          const option = await new sql.Request(transaction)
            .input("QuestionId", sql.Int, answer.questionId)
            .input("OptionId", sql.Int, answer.selectedOptionId).query(`
              SELECT OptionId
              FROM Options
              WHERE QuestionId = @QuestionId
                AND OptionId = @OptionId
            `);

          if (!option.recordset.length) {
            await transaction.rollback();
            return {
              status: "INVALID",
              message: "Selected option is invalid",
            };
          }
        }

        optionId = answer.selectedOptionId ?? null;
      } else {
        await transaction.rollback();
        return {
          status: "INVALID",
          message: "Unsupported question type",
        };
      }

      await this.answersRepository.upsertAnswer(
        transaction,
        attemptId,
        answer.questionId,
        optionId,
        textAnswer,
      );

      await transaction.commit();

      return {
        status: "SUCCESS",
        data: {
          message: "Answer saved",
          attemptId,
          questionId: answer.questionId,
          saved: true,
        },
      };
    } catch (error) {
      await this.rollback(transaction);
      throw error;
    }
  }

  async getActiveAttemptForSubmission(transaction, attemptId, studentId) {
    const result = await new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("StudentId", sql.Int, studentId).query(`
        SELECT
          A.AttemptId,
          A.QuizId,
          DATEADD(
            MINUTE, Q.DurationMinutes, A.StartedAt
          ) AS Deadline,
          CASE WHEN GETDATE() >= DATEADD(
            MINUTE, Q.DurationMinutes, A.StartedAt
          ) THEN 1 ELSE 0 END AS IsExpired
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

    return result.recordset[0] || null;
  }

  async findFinalizedSubmission(attemptId, studentId) {
    const pool = await this.getPool();

    const result = await pool
      .request()
      .input("AttemptId", sql.Int, attemptId)
      .input("StudentId", sql.Int, studentId).query(`
        SELECT
          A.Score,
          A.GradingStatus,
          Q.AllowMultipleAttempts,
          ISNULL((
            SELECT SUM(QU.Points)
            FROM Questions QU
            WHERE QU.QuizId = A.QuizId
          ), 0) AS TotalPoints,
          (
            SELECT COUNT(*)
            FROM Attempts A2
            WHERE A2.QuizId = A.QuizId
              AND A2.StudentId = A.StudentId
              AND A2.IsSubmitted = 1
          ) AS AttemptsUsed
        FROM Attempts A
        INNER JOIN Quizzes Q ON Q.QuizId = A.QuizId
        WHERE A.AttemptId = @AttemptId
          AND A.StudentId = @StudentId
          AND A.IsSubmitted = 1
      `);

    if (!result.recordset.length) return null;

    const attempt = result.recordset[0];
    const score = Number(attempt.Score || 0);
    const totalPoints = Number(attempt.TotalPoints || 0);
    const pending = attempt.GradingStatus === "Pending";
    const passed = !pending && score >= totalPoints * 0.5;
    const allowMultiple =
      attempt.AllowMultipleAttempts === true ||
      attempt.AllowMultipleAttempts === 1;

    return {
      message: "Quiz submitted",
      status: pending ? "Pending" : passed ? "Passed" : "Failed",
      attemptsRemaining: allowMultiple
        ? null
        : Math.max(0, 1 - Number(attempt.AttemptsUsed)),
      ...(pending ? {} : { score, totalPoints, passed }),
    };
  }

  async submit(attemptId, studentId, answers) {
    const pool = await this.getPool();
    const transaction = new sql.Transaction(pool);

    try {
      await transaction.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);

      const attempt = await this.getActiveAttemptForSubmission(
        transaction,
        attemptId,
        studentId,
      );

      if (!attempt) {
        await transaction.rollback();

        const finalizedResult = await this.findFinalizedSubmission(
          attemptId,
          studentId,
        );

        if (finalizedResult) {
          return {
            status: "SUCCESS",
            data: finalizedResult,
          };
        }

        return {
          status: "NOT_FOUND",
          message: "Attempt not found",
        };
      }

      for (const answer of answers) {
        if (
          !answer ||
          !Number.isSafeInteger(answer.questionId) ||
          answer.questionId <= 0
        ) {
          await transaction.rollback();
          return { status: "INVALID", message: "Invalid question ID" };
        }

        const question = await new sql.Request(transaction)
          .input("QuestionId", sql.Int, answer.questionId)
          .input("QuizId", sql.Int, attempt.QuizId).query(`
            SELECT QuestionId, QuestionType
            FROM Questions
            WHERE QuestionId = @QuestionId
              AND QuizId = @QuizId
          `);

        if (!question.recordset.length) {
          await transaction.rollback();
          return {
            status: "INVALID",
            message: "Question does not belong to this quiz",
          };
        }

        const type = question.recordset[0].QuestionType;
        let optionId = null;
        let textAnswer = null;

        if (type === "Essay") {
          if (
            answer.selectedOptionId != null ||
            (answer.textAnswer != null && typeof answer.textAnswer !== "string")
          ) {
            await transaction.rollback();
            return { status: "INVALID", message: "Invalid essay answer" };
          }

          textAnswer = answer.textAnswer?.trim() || null;
        } else if (type === "MCQ" || type === "TrueFalse") {
          if (
            answer.textAnswer != null ||
            (answer.selectedOptionId != null &&
              (!Number.isSafeInteger(answer.selectedOptionId) ||
                answer.selectedOptionId <= 0))
          ) {
            await transaction.rollback();
            return { status: "INVALID", message: "Invalid selected option" };
          }

          if (answer.selectedOptionId != null) {
            const option = await new sql.Request(transaction)
              .input("QuestionId", sql.Int, answer.questionId)
              .input("OptionId", sql.Int, answer.selectedOptionId).query(`
                SELECT OptionId
                FROM Options
                WHERE QuestionId = @QuestionId
                  AND OptionId = @OptionId
              `);

            if (!option.recordset.length) {
              await transaction.rollback();
              return {
                status: "INVALID",
                message: "Selected option is invalid",
              };
            }
          }

          optionId = answer.selectedOptionId ?? null;
        } else {
          await transaction.rollback();
          return { status: "INVALID", message: "Unsupported question type" };
        }

        await this.answersRepository.upsertAnswer(
          transaction,
          attemptId,
          answer.questionId,
          optionId,
          textAnswer,
        );
      }

      await this.answersRepository.insertUnansweredAnswers(
        transaction,
        attemptId,
        attempt.QuizId,
      );

      await this.answersRepository.gradeAnswers(transaction, attemptId);

      const summaryResult = await this.answersRepository.getSubmissionSummary(
        transaction,
        attemptId,
        attempt.QuizId,
      );

      const summary = summaryResult.recordset[0];
      const score = Number(summary.TotalScore);
      const totalPoints = Number(summary.TotalPoints);
      const pendingEssays = Number(summary.PendingEssays);

      if (totalPoints <= 0) {
        await transaction.rollback();
        return { status: "INVALID", message: "Quiz has no valid points" };
      }

      const gradingStatus = pendingEssays > 0 ? "Pending" : "Graded";

      const update = await new sql.Request(transaction)
        .input("AttemptId", sql.Int, attemptId)
        .input("Score", sql.Decimal(8, 2), score)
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

      if (Number(update.recordset[0].UpdatedRows) !== 1) {
        await transaction.rollback();
        return {
          status: "CONFLICT",
          message: "Attempt could not be submitted",
        };
      }

      await this.insertActivity(
        transaction,
        studentId,
        "ATTEMPT_SUBMITTED",
        `Student submitted quiz attempt #${attemptId}`,
        "Attempt",
        attemptId,
      );

      const passed = pendingEssays === 0 && score >= totalPoints * 0.5;

      if (pendingEssays === 0) {
        await this.insertActivity(
          transaction,
          studentId,
          "GRADE_PUBLISHED",
          `Final grade published for attempt #${attemptId}. Score: ${score}`,
          "Attempt",
          attemptId,
        );
      }

      const settings = await new sql.Request(transaction)
        .input("QuizId", sql.Int, attempt.QuizId)
        .input("StudentId", sql.Int, studentId).query(`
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

      const setting = settings.recordset[0];
      const allowMultiple =
        setting.AllowMultipleAttempts === true ||
        setting.AllowMultipleAttempts === 1;

      const attemptsUsed = Number(setting.AttemptsUsed);

      await transaction.commit();

      return {
        status: "SUCCESS",
        data: {
          message: "Quiz submitted",
          status: pendingEssays > 0 ? "Pending" : passed ? "Passed" : "Failed",
          attemptsRemaining: allowMultiple
            ? null
            : Math.max(0, 1 - attemptsUsed),
          ...(pendingEssays === 0 ? { score, totalPoints, passed } : {}),
        },
      };
    } catch (error) {
      await this.rollback(transaction);
      throw error;
    }
  }

  async recordViolation(attemptId, studentId, reason) {
    return this.violationsRepository.recordViolation(
      attemptId,
      studentId,
      reason,
    );
  }

  async findActiveAttempt(quizId, studentId) {
    const pool = await this.getPool();

    const attemptResult = await pool
      .request()
      .input("QuizId", sql.Int, quizId)
      .input("StudentId", sql.Int, studentId).query(`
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

    if (!attemptResult.recordset.length) {
      return {
        status: "NOT_FOUND",
        message: "No active attempt found",
        data: { status: "NotFound" },
      };
    }

    const attempt = attemptResult.recordset[0];

    if (attempt.IsExpired === 1) {
      return {
        status: "CONFLICT",
        message: "Quiz time has expired",
        data: {
          status: "Expired",
          attemptId: attempt.AttemptId,
          startedAt: attempt.StartedAt,
          deadline: attempt.Deadline,
        },
      };
    }

    const answersResult = await pool
      .request()
      .input("AttemptId", sql.Int, attempt.AttemptId).query(`
        SELECT
          AA.QuestionId,
          AA.SelectedOptionId,
          AA.TextAnswer,
          AA.AnsweredAt
        FROM AttemptAnswers AA
        WHERE AA.AttemptId = @AttemptId
        ORDER BY AA.QuestionId
      `);

    return {
      status: "SUCCESS",
      data: {
        message: "Active attempt restored",
        status: "Active",
        attemptId: attempt.AttemptId,
        quizId: attempt.QuizId,
        startedAt: attempt.StartedAt,
        deadline: attempt.Deadline,
        answers: answersResult.recordset,
      },
    };
  }

  async countQuizzesTaken(studentId) {
    const pool = await this.getPool();

    const result = await pool.request().input("StudentId", sql.Int, studentId)
      .query(`
      SELECT COUNT(DISTINCT QuizId) AS QuizzesTaken
      FROM Attempts
      WHERE StudentId = @StudentId
    `);

    return {
      status: "SUCCESS",
      data: {
        quizzesTaken: Number(result.recordset[0].QuizzesTaken),
      },
    };
  }
}

module.exports = StudentAttemptsRepository;
