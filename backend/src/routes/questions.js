const express = require("express");
const router = express.Router();
const { sql, poolPromise } = require("../db");

// ==========================================
// Helpers
// ==========================================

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

function validateQuestionData({ questionText, questionType, points, options }) {
  const type = questionType || "MCQ";
  const questionPoints = Number(points);

  if (
    typeof questionText !== "string" ||
    !questionText.trim() ||
    questionText.trim().length > 4000 ||
    !["MCQ", "TrueFalse", "Essay"].includes(type) ||
    !Number.isFinite(questionPoints) ||
    questionPoints <= 0 ||
    questionPoints > 9999.99 ||
    Math.round(questionPoints * 100) !== questionPoints * 100
  ) {
    return {
      valid: false,
      message: "Invalid question data",
    };
  }

  if (type !== "Essay") {
    if (
      !Array.isArray(options) ||
      options.length < 2 ||
      options.length > 10 ||
      !options.every(
        (option) =>
          option &&
          typeof option.optionText === "string" &&
          option.optionText.trim().length > 0 &&
          option.optionText.trim().length <= 500 &&
          typeof option.isCorrect === "boolean",
      ) ||
      options.filter((option) => option.isCorrect).length !== 1
    ) {
      return {
        valid: false,
        message: "Invalid options. Provide one correct answer only",
      };
    }

    if (type === "TrueFalse" && options.length !== 2) {
      return {
        valid: false,
        message: "TrueFalse questions must have exactly two options",
      };
    }
  }

  return {
    valid: true,
    type,
    questionPoints,
  };
}

// Reassign question orders consecutively: 1, 2, 3...
async function normalizeQuestionOrder(transaction, quizId) {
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

  // First move all positions to unique negative values.
  for (const id of ids) {
    await new sql.Request(transaction)
      .input("QuestionId", sql.Int, id)
      .input("TemporaryOrder", sql.Int, -id).query(`
        UPDATE Questions
        SET QuestionOrder = @TemporaryOrder
        WHERE QuestionId = @QuestionId
      `);
  }

  // Then assign consecutive positive positions.
  for (let i = 0; i < ids.length; i++) {
    await new sql.Request(transaction)
      .input("QuestionId", sql.Int, ids[i])
      .input("QuestionOrder", sql.Int, i + 1).query(`
        UPDATE Questions
        SET QuestionOrder = @QuestionOrder
        WHERE QuestionId = @QuestionId
      `);
  }
}

// ==========================================
// GET /quiz/:quizId
// Student gets questions without correct answers
// ==========================================

router.get("/quiz/:quizId", async (req, res) => {
  try {
    if (!req.user || req.user.role !== "Student") {
      return res.status(403).json({
        message: "Only students can access quiz questions",
      });
    }

    const quizId = Number(req.params.quizId);

    if (!Number.isSafeInteger(quizId) || quizId <= 0) {
      return res.status(400).json({
        message: "Invalid quiz ID",
      });
    }

    const pool = await poolPromise;

    const quiz = await pool
      .request()
      .input("QuizId", sql.Int, quizId)
      .input("StudentId", sql.Int, req.user.userId).query(`
        SELECT Q.QuizId
        FROM Quizzes Q
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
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

    if (quiz.recordset.length === 0) {
      return res.status(404).json({
        message: "Quiz not found or access denied",
      });
    }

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
        LEFT JOIN Options O ON Q.QuestionId = O.QuestionId
        WHERE Q.QuizId = @QuizId
        ORDER BY Q.QuestionOrder, O.OptionId
      `);

    return res.status(200).json({
      questions: result.recordset,
    });
  } catch (error) {
    console.error("Get student questions error:", error.message);

    return res.status(500).json({
      message: "Failed to get questions",
    });
  }
});

// ==========================================
// GET /instructor/quiz/:quizId
// Instructor gets questions including correct answers
// ==========================================

router.get("/instructor/quiz/:quizId", async (req, res) => {
  try {
    if (!requireApprovedInstructor(req, res)) return;

    const quizId = Number(req.params.quizId);

    if (!Number.isSafeInteger(quizId) || quizId <= 0) {
      return res.status(400).json({
        message: "Invalid quiz ID",
      });
    }

    const pool = await poolPromise;

    const quiz = await pool
      .request()
      .input("QuizId", sql.Int, quizId)
      .input("InstructorId", sql.Int, req.user.userId).query(`
        SELECT Q.QuizId
        FROM Quizzes Q
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
        WHERE Q.QuizId = @QuizId
          AND C.InstructorId = @InstructorId
      `);

    if (quiz.recordset.length === 0) {
      return res.status(404).json({
        message: "Quiz not found or you do not own this quiz",
      });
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
        LEFT JOIN Options O ON Q.QuestionId = O.QuestionId
        WHERE Q.QuizId = @QuizId
        ORDER BY Q.QuestionOrder, O.OptionId
      `);

    return res.status(200).json({
      questions: result.recordset,
    });
  } catch (error) {
    console.error("Get instructor questions error:", error.message);

    return res.status(500).json({
      message: "Failed to get instructor questions",
    });
  }
});

// ==========================================
// POST /
// Add a question to the END of a draft quiz
// ==========================================

router.post("/", async (req, res) => {
  let transaction;

  try {
    if (!requireApprovedInstructor(req, res)) return;

    const { quizId, questionText, questionType, points, options } = req.body;

    if (!Number.isSafeInteger(quizId) || quizId <= 0) {
      return res.status(400).json({
        message: "Invalid quiz ID",
      });
    }

    const validation = validateQuestionData({
      questionText,
      questionType,
      points: points === undefined ? 1 : points,
      options,
    });

    if (!validation.valid) {
      return res.status(400).json({
        message: validation.message,
      });
    }

    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin();

    const quiz = await new sql.Request(transaction)
      .input("QuizId", sql.Int, quizId)
      .input("InstructorId", sql.Int, req.user.userId).query(`
        SELECT Q.QuizId
        FROM Quizzes Q WITH (UPDLOCK, HOLDLOCK)
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
        WHERE Q.QuizId = @QuizId
          AND C.InstructorId = @InstructorId
          AND Q.IsPublished = 0
      `);

    if (quiz.recordset.length === 0) {
      await transaction.rollback();
      transaction = null;

      return res.status(403).json({
        message: "You cannot add questions to this quiz",
      });
    }

    const question = await new sql.Request(transaction)
      .input("QuizId", sql.Int, quizId)
      .input("QuestionText", sql.NVarChar(sql.MAX), questionText.trim())
      .input("QuestionType", sql.NVarChar(20), validation.type)
      .input("Points", sql.Decimal(6, 2), validation.questionPoints).query(`
        INSERT INTO Questions (
          QuizId,
          QuestionText,
          QuestionType,
          Points,
          QuestionOrder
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

    const questionId = question.recordset[0].QuestionId;
    const questionOrder = question.recordset[0].QuestionOrder;

    if (validation.type !== "Essay") {
      for (const option of options) {
        await new sql.Request(transaction)
          .input("QuestionId", sql.Int, questionId)
          .input("OptionText", sql.NVarChar(500), option.optionText.trim())
          .input("IsCorrect", sql.Bit, option.isCorrect).query(`
            INSERT INTO Options (
              QuestionId,
              OptionText,
              IsCorrect
            )
            VALUES (
              @QuestionId,
              @OptionText,
              @IsCorrect
            )
          `);
      }
    }

    await transaction.commit();
    transaction = null;

    return res.status(201).json({
      message: "Question created successfully",
      questionId,
      questionOrder,
      questionType: validation.type,
    });
  } catch (error) {
    if (transaction) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Question rollback error:", rollbackError.message);
      }
    }

    console.error("Create question error:", error.message);

    return res.status(500).json({
      message: "Failed to create question",
    });
  }
});

// ==========================================
// PUT /:questionId
// Edit a question in a draft quiz
// ==========================================

router.put("/:questionId", async (req, res) => {
  let transaction;

  try {
    if (!requireApprovedInstructor(req, res)) return;

    const questionId = Number(req.params.questionId);

    if (!Number.isSafeInteger(questionId) || questionId <= 0) {
      return res.status(400).json({
        message: "Invalid question ID",
      });
    }

    const { questionText, questionType, points, options } = req.body;

    const validation = validateQuestionData({
      questionText,
      questionType,
      points,
      options,
    });

    if (!validation.valid) {
      return res.status(400).json({
        message: validation.message,
      });
    }

    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin();

    const check = await new sql.Request(transaction)
      .input("QuestionId", sql.Int, questionId)
      .input("InstructorId", sql.Int, req.user.userId).query(`
        SELECT Q.QuestionId, Q.QuizId
        FROM Questions Q
        INNER JOIN Quizzes Z WITH (UPDLOCK, HOLDLOCK)
          ON Q.QuizId = Z.QuizId
        INNER JOIN Courses C ON Z.CourseId = C.CourseId
        WHERE Q.QuestionId = @QuestionId
          AND C.InstructorId = @InstructorId
          AND Z.IsPublished = 0
      `);

    if (check.recordset.length === 0) {
      await transaction.rollback();
      transaction = null;

      return res.status(404).json({
        message: "Question not found or cannot be edited",
      });
    }

    const existingAnswers = await new sql.Request(transaction).input(
      "QuestionId",
      sql.Int,
      questionId,
    ).query(`
        SELECT COUNT(*) AS AnswerCount
        FROM AttemptAnswers
        WHERE QuestionId = @QuestionId
      `);

    if (existingAnswers.recordset[0].AnswerCount > 0) {
      await transaction.rollback();
      transaction = null;

      return res.status(409).json({
        message: "Cannot edit a question that has student answers",
      });
    }

    await new sql.Request(transaction)
      .input("QuestionId", sql.Int, questionId)
      .input("QuestionText", sql.NVarChar(sql.MAX), questionText.trim())
      .input("QuestionType", sql.NVarChar(20), validation.type)
      .input("Points", sql.Decimal(6, 2), validation.questionPoints).query(`
        UPDATE Questions
        SET
          QuestionText = @QuestionText,
          QuestionType = @QuestionType,
          Points = @Points
        WHERE QuestionId = @QuestionId
      `);

    await new sql.Request(transaction).input("QuestionId", sql.Int, questionId)
      .query(`
        DELETE FROM Options
        WHERE QuestionId = @QuestionId
      `);

    if (validation.type !== "Essay") {
      for (const option of options) {
        await new sql.Request(transaction)
          .input("QuestionId", sql.Int, questionId)
          .input("OptionText", sql.NVarChar(500), option.optionText.trim())
          .input("IsCorrect", sql.Bit, option.isCorrect).query(`
            INSERT INTO Options (
              QuestionId,
              OptionText,
              IsCorrect
            )
            VALUES (
              @QuestionId,
              @OptionText,
              @IsCorrect
            )
          `);
      }
    }

    await transaction.commit();
    transaction = null;

    return res.status(200).json({
      message: "Question updated successfully",
      questionId,
    });
  } catch (error) {
    if (transaction) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Update rollback error:", rollbackError.message);
      }
    }

    console.error("Update question error:", error.message);

    return res.status(500).json({
      message: "Failed to update question",
    });
  }
});

// ==========================================
// PATCH /quiz/:quizId/reorder
// Save the new question order
// Body: { "questionIds": [12, 8, 15] }
// ==========================================

router.patch("/quiz/:quizId/reorder", async (req, res) => {
  let transaction;

  try {
    if (!requireApprovedInstructor(req, res)) return;

    const quizId = Number(req.params.quizId);
    const { questionIds } = req.body;

    if (
      !Number.isSafeInteger(quizId) ||
      quizId <= 0 ||
      !Array.isArray(questionIds) ||
      !questionIds.every((id) => Number.isSafeInteger(id) && id > 0) ||
      new Set(questionIds).size !== questionIds.length
    ) {
      return res.status(400).json({
        message: "Invalid question order",
      });
    }

    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin();

    const quiz = await new sql.Request(transaction)
      .input("QuizId", sql.Int, quizId)
      .input("InstructorId", sql.Int, req.user.userId).query(`
        SELECT Q.QuizId
        FROM Quizzes Q WITH (UPDLOCK, HOLDLOCK)
        INNER JOIN Courses C ON Q.CourseId = C.CourseId
        WHERE Q.QuizId = @QuizId
          AND C.InstructorId = @InstructorId
          AND Q.IsPublished = 0
      `);

    if (quiz.recordset.length === 0) {
      await transaction.rollback();
      transaction = null;

      return res.status(403).json({
        message: "You cannot reorder questions in this quiz",
      });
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

    const currentIds = current.recordset.map((row) => row.QuestionId);

    const requestedIds = [...questionIds].sort((a, b) => a - b);
    const actualIds = [...currentIds].sort((a, b) => a - b);

    if (
      requestedIds.length !== actualIds.length ||
      requestedIds.some((id, index) => id !== actualIds[index])
    ) {
      await transaction.rollback();
      transaction = null;

      return res.status(400).json({
        message: "The question list does not match this quiz",
      });
    }

    // Temporary unique positions prevent order conflicts.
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

    // Save the requested order.
    for (let i = 0; i < questionIds.length; i++) {
      await new sql.Request(transaction)
        .input("QuestionId", sql.Int, questionIds[i])
        .input("QuizId", sql.Int, quizId)
        .input("QuestionOrder", sql.Int, i + 1).query(`
          UPDATE Questions
          SET QuestionOrder = @QuestionOrder
          WHERE QuestionId = @QuestionId
            AND QuizId = @QuizId
        `);
    }

    await transaction.commit();
    transaction = null;

    return res.status(200).json({
      message: "Question order updated successfully",
      questionIds,
    });
  } catch (error) {
    if (transaction) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Reorder rollback error:", rollbackError.message);
      }
    }

    console.error("Reorder questions error:", error.message);

    return res.status(500).json({
      message: "Failed to reorder questions",
    });
  }
});

// ==========================================
// DELETE /:questionId
// Delete a question from a draft quiz
// ==========================================

router.delete("/:questionId", async (req, res) => {
  let transaction;

  try {
    if (!requireApprovedInstructor(req, res)) return;

    const questionId = Number(req.params.questionId);

    if (!Number.isSafeInteger(questionId) || questionId <= 0) {
      return res.status(400).json({
        message: "Invalid question ID",
      });
    }

    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin();

    const check = await new sql.Request(transaction)
      .input("QuestionId", sql.Int, questionId)
      .input("InstructorId", sql.Int, req.user.userId).query(`
        SELECT Q.QuestionId, Q.QuizId
        FROM Questions Q
        INNER JOIN Quizzes Z WITH (UPDLOCK, HOLDLOCK)
          ON Q.QuizId = Z.QuizId
        INNER JOIN Courses C ON Z.CourseId = C.CourseId
        WHERE Q.QuestionId = @QuestionId
          AND C.InstructorId = @InstructorId
          AND Z.IsPublished = 0
      `);

    if (check.recordset.length === 0) {
      await transaction.rollback();
      transaction = null;

      return res.status(404).json({
        message: "Question not found or cannot be deleted",
      });
    }

    const quizId = check.recordset[0].QuizId;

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
      transaction = null;

      return res.status(409).json({
        message: "Cannot delete a question that has student answers",
      });
    }

    await new sql.Request(transaction).input("QuestionId", sql.Int, questionId)
      .query(`
        DELETE FROM Options
        WHERE QuestionId = @QuestionId;

        DELETE FROM Questions
        WHERE QuestionId = @QuestionId;
      `);

    await normalizeQuestionOrder(transaction, quizId);

    await transaction.commit();
    transaction = null;

    return res.status(200).json({
      message: "Question deleted successfully",
    });
  } catch (error) {
    if (transaction) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Delete rollback error:", rollbackError.message);
      }
    }

    console.error("Delete question error:", error.message);

    return res.status(500).json({
      message: "Failed to delete question",
    });
  }
});

module.exports = router;
