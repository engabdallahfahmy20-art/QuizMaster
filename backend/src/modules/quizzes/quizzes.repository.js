const { sql, connectDatabase } = require("../../config/database");

const studentQuizAvailability = `
  AND NOT EXISTS (
    SELECT 1
    FROM Attempts A
    WHERE A.QuizId = Q.QuizId
      AND A.StudentId = @studentId
      AND A.IsSubmitted = 1
      AND A.Score IS NOT NULL
      AND A.GradingStatus = 'Graded'
      AND A.Score >= (
        SELECT ISNULL(SUM(P.Points), 0) * 0.5
        FROM Questions P
        WHERE P.QuizId = Q.QuizId
      )
      AND (
        SELECT ISNULL(SUM(P.Points), 0)
        FROM Questions P
        WHERE P.QuizId = Q.QuizId
      ) > 0
  )
  AND (
    Q.AllowMultipleAttempts = 1
    OR NOT EXISTS (
      SELECT 1
      FROM Attempts A
      WHERE A.QuizId = Q.QuizId
        AND A.StudentId = @studentId
        AND A.IsSubmitted = 1
    )
  )
`;

class QuizzesRepository {
  async getPool() {
    return connectDatabase();
  }

  async findAllForInstructor(instructorId) {
    const pool = await this.getPool();

    const result = await pool
      .request()
      .input("instructorId", sql.Int, instructorId).query(`
        SELECT
          Q.QuizId,
          Q.CourseId,
          Q.Title,
          Q.Description,
          Q.DurationMinutes,
          Q.AllowMultipleAttempts,
          Q.IsPublished
        FROM Quizzes Q
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
        WHERE C.InstructorId = @instructorId
        ORDER BY Q.CreatedAt DESC
      `);

    return result.recordset;
  }

  async findAllForStudent(studentId) {
    const pool = await this.getPool();

    const result = await pool.request().input("studentId", sql.Int, studentId)
      .query(`
        SELECT
          Q.QuizId,
          Q.CourseId,
          Q.Title,
          Q.Description,
          Q.DurationMinutes,
          Q.AllowMultipleAttempts,
          Q.IsPublished
        FROM Quizzes Q
        INNER JOIN Enrollments E ON Q.CourseId = E.CourseId
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
        INNER JOIN Users U ON C.InstructorId = U.UserId
        INNER JOIN InstructorProfiles IP ON U.UserId = IP.UserId
        WHERE E.StudentId = @studentId
          AND Q.IsPublished = 1
          AND C.IsActive = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
          ${studentQuizAvailability}
        ORDER BY Q.CreatedAt DESC
      `);

    return result.recordset;
  }

  async findByCourseForStudent(courseId, studentId) {
    const pool = await this.getPool();

    const result = await pool
      .request()
      .input("CourseId", sql.Int, courseId)
      .input("studentId", sql.Int, studentId).query(`
        SELECT
          Q.QuizId,
          Q.Title,
          Q.Description,
          Q.DurationMinutes,
          Q.AllowMultipleAttempts,
          Q.IsPublished
        FROM Quizzes Q
        INNER JOIN Enrollments E ON Q.CourseId = E.CourseId
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
        INNER JOIN Users U ON C.InstructorId = U.UserId
        INNER JOIN InstructorProfiles IP ON U.UserId = IP.UserId
        WHERE Q.CourseId = @CourseId
          AND E.StudentId = @studentId
          AND Q.IsPublished = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
          ${studentQuizAvailability}
        ORDER BY Q.CreatedAt DESC
      `);

    return result.recordset;
  }

  async findByCourseForInstructor(courseId, instructorId) {
    const pool = await this.getPool();

    const result = await pool
      .request()
      .input("CourseId", sql.Int, courseId)
      .input("instructorId", sql.Int, instructorId).query(`
        SELECT
          Q.QuizId,
          Q.Title,
          Q.Description,
          Q.DurationMinutes,
          Q.AllowMultipleAttempts,
          Q.IsPublished
        FROM Quizzes Q
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
        WHERE Q.CourseId = @CourseId
          AND C.InstructorId = @instructorId
        ORDER BY Q.CreatedAt DESC
      `);

    return result.recordset;
  }

  async findByIdForStudent(quizId, studentId) {
    const pool = await this.getPool();

    const result = await pool
      .request()
      .input("QuizId", sql.Int, quizId)
      .input("studentId", sql.Int, studentId).query(`
        SELECT
          Q.QuizId,
          Q.CourseId,
          Q.Title,
          Q.Description,
          Q.DurationMinutes,
          Q.AllowMultipleAttempts,
          Q.IsPublished
        FROM Quizzes Q
        INNER JOIN Enrollments E ON Q.CourseId = E.CourseId
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
        INNER JOIN Users U ON C.InstructorId = U.UserId
        INNER JOIN InstructorProfiles IP ON U.UserId = IP.UserId
        WHERE Q.QuizId = @QuizId
          AND E.StudentId = @studentId
          AND Q.IsPublished = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
          AND C.IsActive = 1
          ${studentQuizAvailability}
      `);

    return result.recordset[0] || null;
  }

  async findByIdForInstructor(quizId, instructorId) {
    const pool = await this.getPool();

    const result = await pool
      .request()
      .input("QuizId", sql.Int, quizId)
      .input("instructorId", sql.Int, instructorId).query(`
        SELECT
          Q.QuizId,
          Q.CourseId,
          Q.Title,
          Q.Description,
          Q.DurationMinutes,
          Q.AllowMultipleAttempts,
          Q.IsPublished
        FROM Quizzes Q
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
        WHERE Q.QuizId = @QuizId
          AND C.InstructorId = @instructorId
          AND C.IsActive = 1
      `);

    return result.recordset[0] || null;
  }

  async create(quizData, instructorId) {
    const pool = await this.getPool();
    const transaction = new sql.Transaction(pool);
    let committed = false;

    try {
      await transaction.begin();

      const courseResult = await transaction
        .request()
        .input("CourseId", sql.Int, quizData.courseId)
        .input("InstructorId", sql.Int, instructorId).query(`
          SELECT CourseId
          FROM Courses
          WHERE CourseId = @CourseId
            AND InstructorId = @InstructorId
            AND IsActive = 1
        `);

      if (courseResult.recordset.length === 0) {
        await transaction.rollback();
        return null;
      }

      const result = await transaction
        .request()
        .input("CourseId", sql.Int, quizData.courseId)
        .input("Title", sql.NVarChar(150), quizData.title.trim())
        .input(
          "Description",
          sql.NVarChar(500),
          quizData.description ? quizData.description.trim() : null,
        )
        .input("DurationMinutes", sql.Int, quizData.durationMinutes)
        .input(
          "AllowMultipleAttempts",
          sql.Bit,
          quizData.allowMultipleAttempts ?? false,
        ).query(`
          INSERT INTO Quizzes (
            CourseId,
            Title,
            Description,
            DurationMinutes,
            AllowMultipleAttempts
          )
          OUTPUT INSERTED.QuizId, INSERTED.Title
          VALUES (
            @CourseId,
            @Title,
            @Description,
            @DurationMinutes,
            @AllowMultipleAttempts
          )
        `);

      const quiz = result.recordset[0];

      await this.insertActivity(
        transaction,
        instructorId,
        "QUIZ_CREATED",
        `New quiz created: ${quiz.Title}`,
        quiz.QuizId,
      );

      await transaction.commit();
      committed = true;

      return quiz;
    } catch (error) {
      if (!committed) {
        try {
          await transaction.rollback();
        } catch (_) {
          // Preserve the original database error.
        }
      }
      throw error;
    }
  }

  async publish(quizId, instructorId) {
    const pool = await this.getPool();
    const transaction = new sql.Transaction(pool);
    let committed = false;

    try {
      await transaction.begin();

      const result = await transaction
        .request()
        .input("QuizId", sql.Int, quizId)
        .input("InstructorId", sql.Int, instructorId).query(`
          UPDATE Q
          SET IsPublished = 1
          OUTPUT INSERTED.QuizId, INSERTED.Title
          FROM Quizzes Q
          INNER JOIN Courses C ON Q.CourseId = C.CourseId
          WHERE Q.QuizId = @QuizId
            AND C.InstructorId = @InstructorId
            AND C.IsActive = 1
            AND Q.IsPublished = 0
        `);

      if (result.recordset.length === 0) {
        await transaction.rollback();
        return false;
      }

      const quiz = result.recordset[0];

      await this.insertActivity(
        transaction,
        instructorId,
        "QUIZ_PUBLISHED",
        `Quiz published: ${quiz.Title}`,
        quiz.QuizId,
      );

      await transaction.commit();
      committed = true;

      return true;
    } catch (error) {
      if (!committed) {
        try {
          await transaction.rollback();
        } catch (_) {
          // Preserve the original database error.
        }
      }
      throw error;
    }
  }

  async insertActivity(transaction, userId, activityType, description, quizId) {
    await transaction
      .request()
      .input("ActorUserId", sql.Int, userId)
      .input("ActivityType", sql.NVarChar(50), activityType)
      .input("Description", sql.NVarChar(500), description)
      .input("RelatedEntityType", sql.NVarChar(50), "Quiz")
      .input("RelatedEntityId", sql.Int, quizId).query(`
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

  async delete(quizId, instructorId) {
    const pool = await this.getPool();
    const transaction = new sql.Transaction(pool);
    let committed = false;

    try {
      await transaction.begin();

      const quizResult = await transaction
        .request()
        .input("QuizId", sql.Int, quizId)
        .input("InstructorId", sql.Int, instructorId).query(`
          SELECT Q.QuizId, Q.Title
          FROM Quizzes Q WITH (UPDLOCK, HOLDLOCK)
          INNER JOIN Courses C ON C.CourseId = Q.CourseId
          WHERE Q.QuizId = @QuizId
            AND C.InstructorId = @InstructorId
        `);

      if (quizResult.recordset.length === 0) {
        await transaction.rollback();
        return { status: "NOT_FOUND" };
      }

      const attemptsResult = await transaction
        .request()
        .input("QuizId", sql.Int, quizId).query(`
          SELECT COUNT(*) AS AttemptCount
          FROM Attempts
          WHERE QuizId = @QuizId
        `);

      if (attemptsResult.recordset[0].AttemptCount > 0) {
        await transaction.rollback();
        return { status: "HAS_ATTEMPTS" };
      }

      const quiz = quizResult.recordset[0];

      // Preserve the admin activity log.
      await this.insertActivity(
        transaction,
        instructorId,
        "QUIZ_DELETED",
        `Quiz deleted: ${quiz.Title}`,
        quizId,
      );

      // Remove dependent question options first.
      await transaction.request().input("QuizId", sql.Int, quizId).query(`
          DELETE O
          FROM Options O
          INNER JOIN Questions Q ON Q.QuestionId = O.QuestionId
          WHERE Q.QuizId = @QuizId;

          DELETE FROM Questions
          WHERE QuizId = @QuizId;

          DELETE FROM Quizzes
          WHERE QuizId = @QuizId;
        `);

      await transaction.commit();
      committed = true;

      return { status: "DELETED" };
    } catch (error) {
      if (!committed) {
        try {
          await transaction.rollback();
        } catch (_) {
          // Preserve the original database error.
        }
      }

      throw error;
    }
  }

}

module.exports = QuizzesRepository;
