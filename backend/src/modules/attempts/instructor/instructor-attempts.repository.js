const { sql } = require("../../../config/database");
const AttemptsRepository = require("../attempts.repository");

class InstructorAttemptsRepository extends AttemptsRepository {
  async findMyResults(instructorId) {
    const pool = await this.getPool();

    const result = await pool
      .request()
      .input("InstructorId", sql.Int, instructorId).query(`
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

    return result.recordset;
  }

  async findPendingEssays(instructorId) {
    const pool = await this.getPool();

    const result = await pool
      .request()
      .input("InstructorId", sql.Int, instructorId).query(`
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
        INNER JOIN Attempts A ON A.AttemptId = AA.AttemptId
        INNER JOIN Questions QU ON QU.QuestionId = AA.QuestionId
        INNER JOIN Quizzes Q ON Q.QuizId = A.QuizId
        INNER JOIN Courses C ON C.CourseId = Q.CourseId
        INNER JOIN Users U ON U.UserId = A.StudentId
        WHERE C.InstructorId = @InstructorId
          AND A.IsSubmitted = 1
          AND QU.QuestionType = 'Essay'
          AND AA.IsGraded = 0
        ORDER BY AA.AnsweredAt ASC
      `);

    return result.recordset;
  }

  async findEssaySubmissions(quizId, instructorId) {
    const pool = await this.getPool();

    const result = await pool
      .request()
      .input("QuizId", sql.Int, quizId)
      .input("InstructorId", sql.Int, instructorId).query(`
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
            END) = 0 THEN 'Graded'
            ELSE 'Pending'
          END AS GradingStatus
        FROM Attempts A
        INNER JOIN Quizzes Q ON Q.QuizId = A.QuizId
        INNER JOIN Courses C ON C.CourseId = Q.CourseId
        INNER JOIN Users U ON U.UserId = A.StudentId
        INNER JOIN AttemptAnswers AA ON AA.AttemptId = A.AttemptId
        INNER JOIN Questions QU ON QU.QuestionId = AA.QuestionId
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

    return result.recordset;
  }

  async findEssayAnswers(attemptId, instructorId) {
    const pool = await this.getPool();

    const result = await pool
      .request()
      .input("AttemptId", sql.Int, attemptId)
      .input("InstructorId", sql.Int, instructorId).query(`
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
        INNER JOIN Quizzes Q ON Q.QuizId = A.QuizId
        INNER JOIN Courses C ON C.CourseId = Q.CourseId
        INNER JOIN Users U ON U.UserId = A.StudentId
        INNER JOIN AttemptAnswers AA ON AA.AttemptId = A.AttemptId
        INNER JOIN Questions QU ON QU.QuestionId = AA.QuestionId
        WHERE A.AttemptId = @AttemptId
          AND C.InstructorId = @InstructorId
          AND A.IsSubmitted = 1
          AND QU.QuestionType = 'Essay'
        ORDER BY QU.QuestionOrder
      `);

    return result.recordset;
  }

  async gradeEssay(attemptId, questionId, instructorId, pointsEarned) {
    const pool = await this.getPool();
    const transaction = new sql.Transaction(pool);

    try {
      await transaction.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);

      const answerResult = await new sql.Request(transaction)
        .input("AttemptId", sql.Int, attemptId)
        .input("QuestionId", sql.Int, questionId)
        .input("InstructorId", sql.Int, instructorId).query(`
          SELECT
            AA.IsGraded,
            QU.Points
          FROM AttemptAnswers AA WITH (UPDLOCK, HOLDLOCK)
          INNER JOIN Attempts A ON A.AttemptId = AA.AttemptId
          INNER JOIN Questions QU ON QU.QuestionId = AA.QuestionId
          INNER JOIN Quizzes Q ON Q.QuizId = A.QuizId
          INNER JOIN Courses C ON C.CourseId = Q.CourseId
          WHERE AA.AttemptId = @AttemptId
            AND AA.QuestionId = @QuestionId
            AND A.IsSubmitted = 1
            AND QU.QuestionType = 'Essay'
            AND C.InstructorId = @InstructorId
        `);

      if (!answerResult.recordset.length) {
        await transaction.rollback();
        return {
          status: "NOT_FOUND",
          message: "Essay answer not found",
        };
      }

      const answer = answerResult.recordset[0];
      const maxPoints = Number(answer.Points);

      if (answer.IsGraded) {
        await transaction.rollback();
        return {
          status: "CONFLICT",
          message: "This essay answer has already been graded",
        };
      }

      if (pointsEarned > maxPoints) {
        await transaction.rollback();
        return {
          status: "INVALID",
          message: `Maximum points for this question is ${maxPoints}`,
        };
      }

      await new sql.Request(transaction)
        .input("AttemptId", sql.Int, attemptId)
        .input("QuestionId", sql.Int, questionId)
        .input("PointsEarned", sql.Decimal(8, 2), pointsEarned).query(`
          UPDATE AttemptAnswers
          SET
            PointsEarned = @PointsEarned,
            IsGraded = 1,
            GradedAt = GETDATE()
          WHERE AttemptId = @AttemptId
            AND QuestionId = @QuestionId
        `);

      const summaryResult = await new sql.Request(transaction).input(
        "AttemptId",
        sql.Int,
        attemptId,
      ).query(`
        SELECT
          ISNULL(SUM(AA.PointsEarned), 0) AS TotalScore,
          SUM(CASE
            WHEN QU.QuestionType = 'Essay'
              AND AA.IsGraded = 0
            THEN 1 ELSE 0
          END) AS PendingEssays
        FROM AttemptAnswers AA
        INNER JOIN Questions QU ON QU.QuestionId = AA.QuestionId
        WHERE AA.AttemptId = @AttemptId
      `);

      const summary = summaryResult.recordset[0];
      const totalScore = Number(summary.TotalScore);
      const pendingEssays = Number(summary.PendingEssays) || 0;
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
            AND IsSubmitted = 1
        `);

      if (pendingEssays === 0) {
        await this.insertActivity(
          transaction,
          instructorId,
          "GRADE_PUBLISHED",
          `Final grade published for attempt #${attemptId}. Score: ${totalScore}`,
          "Attempt",
          attemptId,
        );
      }

      await transaction.commit();

      return {
        status: "SUCCESS",
        data: {
          message: "Essay answer graded successfully",
          score: totalScore,
          gradingStatus,
          pendingEssays,
        },
      };
    } catch (error) {
      await this.rollback(transaction);
      throw error;
    }
  }

  async findCourseProgress(courseId, instructorId) {
    const pool = await this.getPool();

    const courseResult = await pool
      .request()
      .input("CourseId", sql.Int, courseId)
      .input("InstructorId", sql.Int, instructorId).query(`
      SELECT CourseId, CourseName
      FROM Courses
      WHERE CourseId = @CourseId
        AND InstructorId = @InstructorId
    `);

    if (courseResult.recordset.length === 0) {
      return {
        status: "NOT_FOUND",
        message: "Course not found",
      };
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

    return {
      status: "SUCCESS",
      data: {
        course: courseResult.recordset[0],
        summary: {
          enrolledStudents: students.length,
          startedStudents: students.filter(
            (student) => student.HasStarted === 1,
          ).length,
          submittedStudents: students.filter(
            (student) => student.HasSubmitted === 1,
          ).length,
        },
        students,
      },
    };
  }

  async findMyResults(instructorId) {
    const pool = await this.getPool();

    const result = await pool
      .request()
      .input("InstructorId", sql.Int, instructorId).query(`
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

    return result.recordset;
  }

  async findCourseProgress(courseId, instructorId) {
    const pool = await this.getPool();

    const courseResult = await pool
      .request()
      .input("CourseId", sql.Int, courseId)
      .input("InstructorId", sql.Int, instructorId).query(`
      SELECT CourseId, CourseName
      FROM Courses
      WHERE CourseId = @CourseId
        AND InstructorId = @InstructorId
    `);

    if (!courseResult.recordset.length) {
      return null;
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

    return {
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
    };
    }

}

module.exports = InstructorAttemptsRepository;
