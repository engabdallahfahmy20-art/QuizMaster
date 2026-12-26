const { sql, connectDatabase } = require("../../config/database");

class QuestionsRepository {
  async canStudentAccessQuiz(quizId, studentId) {
    const pool = await connectDatabase();

    const result = await pool
      .request()
      .input("QuizId", sql.Int, quizId)
      .input("StudentId", sql.Int, studentId).query(`
        SELECT Q.QuizId
        FROM Quizzes Q
        INNER JOIN Courses C ON C.CourseId = Q.CourseId
        INNER JOIN Enrollments E ON E.CourseId = C.CourseId
        INNER JOIN Users U ON U.UserId = C.InstructorId
        INNER JOIN InstructorProfiles IP ON IP.UserId = U.UserId
        WHERE Q.QuizId = @QuizId
          AND E.StudentId = @StudentId
          AND Q.IsPublished = 1
          AND C.IsActive = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
      `);

    return result.recordset.length > 0;
  }

  async findStudentQuestions(quizId) {
    const pool = await connectDatabase();

    const result = await pool.request().input("QuizId", sql.Int, quizId).query(`
        SELECT
          Q.QuestionId,
          Q.QuestionText,
          Q.QuestionType,
          Q.Points,
          Q.QuestionOrder,
          O.OptionId,
          O.OptionText
        FROM Questions Q
        LEFT JOIN Options O ON O.QuestionId = Q.QuestionId
        WHERE Q.QuizId = @QuizId
        ORDER BY Q.QuestionOrder, O.OptionId
      `);

    return result.recordset;
  }

  async findInstructorQuestions(quizId, instructorId) {
    const pool = await connectDatabase();

    const ownership = await pool
      .request()
      .input("QuizId", sql.Int, quizId)
      .input("InstructorId", sql.Int, instructorId).query(`
        SELECT Q.QuizId
        FROM Quizzes Q
        INNER JOIN Courses C ON C.CourseId = Q.CourseId
        WHERE Q.QuizId = @QuizId
          AND C.InstructorId = @InstructorId
      `);

    if (ownership.recordset.length === 0) {
      return null;
    }

    const result = await pool.request().input("QuizId", sql.Int, quizId).query(`
        SELECT
          Q.QuestionId,
          Q.QuestionText,
          Q.QuestionType,
          Q.Points,
          Q.QuestionOrder,
          O.OptionId,
          O.OptionText,
          O.IsCorrect
        FROM Questions Q
        LEFT JOIN Options O ON O.QuestionId = Q.QuestionId
        WHERE Q.QuizId = @QuizId
        ORDER BY Q.QuestionOrder, O.OptionId
      `);

    return result.recordset;
  }

  async createQuestion(data, instructorId) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    try {
      await transaction.begin();

      const quiz = await new sql.Request(transaction)
        .input("QuizId", sql.Int, data.quizId)
        .input("InstructorId", sql.Int, instructorId).query(`
          SELECT Q.QuizId
          FROM Quizzes Q WITH (UPDLOCK, HOLDLOCK)
          INNER JOIN Courses C ON C.CourseId = Q.CourseId
          WHERE Q.QuizId = @QuizId
            AND C.InstructorId = @InstructorId
            AND Q.IsPublished = 0
        `);

      if (quiz.recordset.length === 0) {
        await transaction.rollback();
        return { status: "NOT_ALLOWED" };
      }

      const inserted = await new sql.Request(transaction)
        .input("QuizId", sql.Int, data.quizId)
        .input("QuestionText", sql.NVarChar(sql.MAX), data.questionText.trim())
        .input("QuestionType", sql.NVarChar(20), data.questionType)
        .input("Points", sql.Decimal(6, 2), data.points).query(`
          INSERT INTO Questions (
            QuizId, QuestionText, QuestionType, Points, QuestionOrder
          )
          OUTPUT
            INSERTED.QuestionId,
            INSERTED.QuestionOrder
          VALUES (
            @QuizId,
            @QuestionText,
            @QuestionType,
            @Points,
            (
              SELECT ISNULL(MAX(QuestionOrder), 0) + 1
              FROM Questions
              WHERE QuizId = @QuizId
            )
          )
        `);

      const question = inserted.recordset[0];

      await this.insertOptions(
        transaction,
        question.QuestionId,
        data.options,
        data.questionType,
      );

      await transaction.commit();

      return {
        status: "CREATED",
        questionId: question.QuestionId,
        questionOrder: question.QuestionOrder,
      };
    } catch (error) {
      await this.rollback(transaction);
      throw error;
    }
  }

  async updateQuestion(questionId, data, instructorId) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    try {
      await transaction.begin();

      const question = await new sql.Request(transaction)
        .input("QuestionId", sql.Int, questionId)
        .input("InstructorId", sql.Int, instructorId).query(`
          SELECT Q.QuestionId
          FROM Questions Q
          INNER JOIN Quizzes Z WITH (UPDLOCK, HOLDLOCK)
            ON Z.QuizId = Q.QuizId
          INNER JOIN Courses C ON C.CourseId = Z.CourseId
          WHERE Q.QuestionId = @QuestionId
            AND C.InstructorId = @InstructorId
            AND Z.IsPublished = 0
        `);

      if (question.recordset.length === 0) {
        await transaction.rollback();
        return { status: "NOT_FOUND" };
      }

      const answers = await new sql.Request(transaction).input(
        "QuestionId",
        sql.Int,
        questionId,
      ).query(`
          SELECT COUNT(*) AS AnswerCount
          FROM AttemptAnswers
          WHERE QuestionId = @QuestionId
        `);

      if (answers.recordset[0].AnswerCount > 0) {
        await transaction.rollback();
        return { status: "HAS_ANSWERS" };
      }

      await new sql.Request(transaction)
        .input("QuestionId", sql.Int, questionId)
        .input("QuestionText", sql.NVarChar(sql.MAX), data.questionText.trim())
        .input("QuestionType", sql.NVarChar(20), data.questionType)
        .input("Points", sql.Decimal(6, 2), data.points).query(`
          UPDATE Questions
          SET QuestionText = @QuestionText,
              QuestionType = @QuestionType,
              Points = @Points
          WHERE QuestionId = @QuestionId
        `);

      await new sql.Request(transaction).input(
        "QuestionId",
        sql.Int,
        questionId,
      ).query(`
          DELETE FROM Options
          WHERE QuestionId = @QuestionId
        `);

      await this.insertOptions(
        transaction,
        questionId,
        data.options,
        data.questionType,
      );

      await transaction.commit();

      return { status: "UPDATED" };
    } catch (error) {
      await this.rollback(transaction);
      throw error;
    }
  }

  async reorderQuestions(quizId, questionIds, instructorId) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    try {
      await transaction.begin();

      const quiz = await new sql.Request(transaction)
        .input("QuizId", sql.Int, quizId)
        .input("InstructorId", sql.Int, instructorId).query(`
          SELECT Q.QuizId
          FROM Quizzes Q WITH (UPDLOCK, HOLDLOCK)
          INNER JOIN Courses C ON C.CourseId = Q.CourseId
          WHERE Q.QuizId = @QuizId
            AND C.InstructorId = @InstructorId
            AND Q.IsPublished = 0
        `);

      if (quiz.recordset.length === 0) {
        await transaction.rollback();
        return { status: "NOT_ALLOWED" };
      }

      const current = await new sql.Request(transaction).input(
        "QuizId",
        sql.Int,
        quizId,
      ).query(`
          SELECT QuestionId
          FROM Questions
          WHERE QuizId = @QuizId
        `);

      const currentIds = current.recordset
        .map((row) => row.QuestionId)
        .sort((a, b) => a - b);

      const requestedIds = [...questionIds].sort((a, b) => a - b);

      if (
        currentIds.length !== requestedIds.length ||
        currentIds.some((id, index) => id !== requestedIds[index])
      ) {
        await transaction.rollback();
        return { status: "INVALID_LIST" };
      }

      for (const id of questionIds) {
        await new sql.Request(transaction)
          .input("QuestionId", sql.Int, id)
          .input("QuizId", sql.Int, quizId)
          .input("TemporaryOrder", sql.Int, -id).query(`
            UPDATE Questions
            SET QuestionOrder = @TemporaryOrder
            WHERE QuestionId = @QuestionId
              AND QuizId = @QuizId
          `);
      }

      for (let index = 0; index < questionIds.length; index++) {
        await new sql.Request(transaction)
          .input("QuestionId", sql.Int, questionIds[index])
          .input("QuizId", sql.Int, quizId)
          .input("QuestionOrder", sql.Int, index + 1).query(`
            UPDATE Questions
            SET QuestionOrder = @QuestionOrder
            WHERE QuestionId = @QuestionId
              AND QuizId = @QuizId
          `);
      }

      await transaction.commit();

      return { status: "REORDERED" };
    } catch (error) {
      await this.rollback(transaction);
      throw error;
    }
  }

  async deleteQuestion(questionId, instructorId) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    try {
      await transaction.begin();

      const question = await new sql.Request(transaction)
        .input("QuestionId", sql.Int, questionId)
        .input("InstructorId", sql.Int, instructorId).query(`
          SELECT Q.QuestionId, Q.QuizId
          FROM Questions Q
          INNER JOIN Quizzes Z WITH (UPDLOCK, HOLDLOCK)
            ON Z.QuizId = Q.QuizId
          INNER JOIN Courses C ON C.CourseId = Z.CourseId
          WHERE Q.QuestionId = @QuestionId
            AND C.InstructorId = @InstructorId
            AND Z.IsPublished = 0
        `);

      if (question.recordset.length === 0) {
        await transaction.rollback();
        return { status: "NOT_FOUND" };
      }

      const answers = await new sql.Request(transaction).input(
        "QuestionId",
        sql.Int,
        questionId,
      ).query(`
          SELECT COUNT(*) AS AnswerCount
          FROM AttemptAnswers
          WHERE QuestionId = @QuestionId
        `);

      if (answers.recordset[0].AnswerCount > 0) {
        await transaction.rollback();
        return { status: "HAS_ANSWERS" };
      }

      const quizId = question.recordset[0].QuizId;

      await new sql.Request(transaction).input(
        "QuestionId",
        sql.Int,
        questionId,
      ).query(`
          DELETE FROM Options WHERE QuestionId = @QuestionId;
          DELETE FROM Questions WHERE QuestionId = @QuestionId;
        `);

      await this.normalizeQuestionOrder(transaction, quizId);

      await transaction.commit();

      return { status: "DELETED" };
    } catch (error) {
      await this.rollback(transaction);
      throw error;
    }
  }

  async insertOptions(transaction, questionId, options, questionType) {
    if (questionType === "Essay") return;

    for (const option of options) {
      await new sql.Request(transaction)
        .input("QuestionId", sql.Int, questionId)
        .input("OptionText", sql.NVarChar(500), option.optionText.trim())
        .input("IsCorrect", sql.Bit, option.isCorrect).query(`
          INSERT INTO Options (QuestionId, OptionText, IsCorrect)
          VALUES (@QuestionId, @OptionText, @IsCorrect)
        `);
    }
  }

  async normalizeQuestionOrder(transaction, quizId) {
    const result = await new sql.Request(transaction).input(
      "QuizId",
      sql.Int,
      quizId,
    ).query(`
        SELECT QuestionId
        FROM Questions
        WHERE QuizId = @QuizId
        ORDER BY QuestionOrder, QuestionId
      `);

    const ids = result.recordset.map((row) => row.QuestionId);

    for (const id of ids) {
      await new sql.Request(transaction)
        .input("QuestionId", sql.Int, id)
        .input("TemporaryOrder", sql.Int, -id).query(`
          UPDATE Questions
          SET QuestionOrder = @TemporaryOrder
          WHERE QuestionId = @QuestionId
        `);
    }

    for (let index = 0; index < ids.length; index++) {
      await new sql.Request(transaction)
        .input("QuestionId", sql.Int, ids[index])
        .input("QuestionOrder", sql.Int, index + 1).query(`
          UPDATE Questions
          SET QuestionOrder = @QuestionOrder
          WHERE QuestionId = @QuestionId
        `);
    }
  }

  async rollback(transaction) {
    try {
      await transaction.rollback();
    } catch (error) {
      // Preserve the original database error.
    }
  }
}

module.exports = QuestionsRepository;
