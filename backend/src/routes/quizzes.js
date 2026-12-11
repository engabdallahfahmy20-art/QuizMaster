const express = require("express");
const router = express.Router();

const { sql, poolPromise } = require("../db");

// =====================================
// Helper: Validate approved instructor
// =====================================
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

// =====================================
// Helper: Log admin activity
// =====================================

async function logActivity(
  transaction,
  userId,
  activityType,
  description,
  entityType,
  entityId,
) {
  console.log("LOG ACTIVITY CALLED:", {
    userId,
    activityType,
    description,
    entityType,
    entityId,
  });

  const result = await transaction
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

  console.log("LOG ACTIVITY INSERT RESULT:", result.rowsAffected);
}

// =====================================
// Helper: Student quiz availability
// =====================================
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

// =====================================
// Get quizzes based on user role
// =====================================
router.get("/", async (req, res) => {
  try {
    const pool = await poolPromise;
    const request = pool.request();

    let query;

    if (req.user.role === "Instructor") {
      if (!requireApprovedInstructor(req, res)) {
        return;
      }

      request.input("instructorId", sql.Int, req.user.userId);

      query = `
        SELECT
          Q.QuizId,
          Q.CourseId,
          Q.Title,
          Q.Description,
          Q.DurationMinutes,
          Q.AllowMultipleAttempts,
          Q.IsPublished
        FROM Quizzes Q
        INNER JOIN Courses C
          ON Q.CourseId = C.CourseId
        WHERE C.InstructorId = @instructorId
        ORDER BY Q.CreatedAt DESC
      `;
    } else if (req.user.role === "Student") {
      request.input("studentId", sql.Int, req.user.userId);

      query = `
        SELECT
          Q.QuizId,
          Q.CourseId,
          Q.Title,
          Q.Description,
          Q.DurationMinutes,
          Q.AllowMultipleAttempts,
          Q.IsPublished
        FROM Quizzes Q
        INNER JOIN Enrollments E
          ON Q.CourseId = E.CourseId
        INNER JOIN Courses C
          ON Q.CourseId = C.CourseId
        INNER JOIN Users U
          ON C.InstructorId = U.UserId
        INNER JOIN InstructorProfiles IP
          ON U.UserId = IP.UserId
        WHERE E.StudentId = @studentId
          AND Q.IsPublished = 1
          AND C.IsActive = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
          ${studentQuizAvailability}
        ORDER BY Q.CreatedAt DESC
      `;
    } else {
      return res.status(403).json({
        message: "Access denied",
      });
    }

    const result = await request.query(query);

    return res.status(200).json({
      quizzes: result.recordset,
    });
  } catch (error) {
    console.error("Get quizzes error:", error.message);

    return res.status(500).json({
      message: "Failed to get quizzes",
    });
  }
});

// =====================================
// Create quiz
// =====================================
router.post("/", async (req, res) => {
  let transaction;

  try {
    if (!requireApprovedInstructor(req, res)) {
      return;
    }

    const {
      courseId,
      title,
      description,
      durationMinutes,
      allowMultipleAttempts = false,
    } = req.body;

    if (
      !Number.isSafeInteger(courseId) ||
      courseId <= 0 ||
      typeof title !== "string" ||
      !title.trim() ||
      title.trim().length > 150 ||
      !Number.isSafeInteger(durationMinutes) ||
      durationMinutes <= 0 ||
      typeof allowMultipleAttempts !== "boolean" ||
      (description !== undefined &&
        description !== null &&
        typeof description !== "string") ||
      (typeof description === "string" && description.length > 500)
    ) {
      return res.status(400).json({
        message: "Invalid quiz information",
      });
    }

    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin();

    const course = await transaction
      .request()
      .input("CourseId", sql.Int, courseId)
      .input("InstructorId", sql.Int, req.user.userId).query(`
        SELECT CourseId
        FROM Courses
        WHERE CourseId = @CourseId
          AND InstructorId = @InstructorId
           AND IsActive = 1
      `);

    if (course.recordset.length === 0) {
      await transaction.rollback();

      return res.status(403).json({
        message: "You cannot create a quiz for this course",
      });
    }

    const result = await transaction
      .request()
      .input("CourseId", sql.Int, courseId)
      .input("Title", sql.NVarChar(150), title.trim())
      .input(
        "Description",
        sql.NVarChar(500),
        description ? description.trim() : null,
      )
      .input("DurationMinutes", sql.Int, durationMinutes)
      .input("AllowMultipleAttempts", sql.Bit, allowMultipleAttempts).query(`
        INSERT INTO Quizzes (
          CourseId,
          Title,
          Description,
          DurationMinutes,
          AllowMultipleAttempts
        )
        OUTPUT
          INSERTED.QuizId,
          INSERTED.Title
        VALUES (
          @CourseId,
          @Title,
          @Description,
          @DurationMinutes,
          @AllowMultipleAttempts
        )
      `);

    const quiz = result.recordset[0];

    await logActivity(
      transaction,
      req.user.userId,
      "QUIZ_CREATED",
      `New quiz created: ${quiz.Title}`,
      "Quiz",
      quiz.QuizId,
    );

    await transaction.commit();

    return res.status(201).json({
      message: "Quiz created successfully",
      quizId: quiz.QuizId,
    });
  } catch (error) {
    if (transaction && transaction._aborted !== true) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Create quiz rollback error:", rollbackError.message);
      }
    }

    console.error("Create quiz error:", error.message);

    return res.status(500).json({
      message: "Failed to create quiz",
    });
  }
});

// =====================================
// Get quizzes by course
// =====================================
router.get("/course/:courseId", async (req, res) => {
  try {
    const courseId = Number(req.params.courseId);

    if (!Number.isSafeInteger(courseId) || courseId <= 0) {
      return res.status(400).json({
        message: "Invalid course ID",
      });
    }

    const pool = await poolPromise;

    const request = pool.request().input("CourseId", sql.Int, courseId);

    let query;

    if (req.user.role === "Student") {
      request.input("studentId", sql.Int, req.user.userId);

      query = `
        SELECT
          Q.QuizId,
          Q.Title,
          Q.Description,
          Q.DurationMinutes,
          Q.AllowMultipleAttempts,
          Q.IsPublished
        FROM Quizzes Q
        INNER JOIN Enrollments E
          ON Q.CourseId = E.CourseId
        INNER JOIN Courses C
          ON Q.CourseId = C.CourseId
        INNER JOIN Users U
          ON C.InstructorId = U.UserId
        INNER JOIN InstructorProfiles IP
          ON U.UserId = IP.UserId
        WHERE Q.CourseId = @CourseId
          AND E.StudentId = @studentId
          AND Q.IsPublished = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
          ${studentQuizAvailability}
        ORDER BY Q.CreatedAt DESC
      `;
    } else if (req.user.role === "Instructor") {
      if (!requireApprovedInstructor(req, res)) {
        return;
      }

      request.input("instructorId", sql.Int, req.user.userId);

      query = `
        SELECT
          Q.QuizId,
          Q.Title,
          Q.Description,
          Q.DurationMinutes,
          Q.AllowMultipleAttempts,
          Q.IsPublished
        FROM Quizzes Q
        INNER JOIN Courses C
          ON Q.CourseId = C.CourseId
        WHERE Q.CourseId = @CourseId
          AND C.InstructorId = @instructorId
        ORDER BY Q.CreatedAt DESC
      `;
    } else {
      return res.status(403).json({
        message: "Access denied",
      });
    }

    const result = await request.query(query);

    return res.status(200).json({
      quizzes: result.recordset,
    });
  } catch (error) {
    console.error("Get course quizzes error:", error.message);

    return res.status(500).json({
      message: "Failed to get course quizzes",
    });
  }
});

// =====================================
// Publish a quiz
// =====================================
router.patch("/:quizId/publish", async (req, res) => {
  let transaction;

  try {
    if (!requireApprovedInstructor(req, res)) {
      return;
    }

    const quizId = Number(req.params.quizId);

    if (!Number.isSafeInteger(quizId) || quizId <= 0) {
      return res.status(400).json({
        message: "Invalid quiz ID",
      });
    }

    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin();

    const result = await transaction
      .request()
      .input("QuizId", sql.Int, quizId)
      .input("InstructorId", sql.Int, req.user.userId).query(`
        UPDATE Q
        SET IsPublished = 1
        OUTPUT
          INSERTED.QuizId,
          INSERTED.Title
        FROM Quizzes Q
        INNER JOIN Courses C
          ON Q.CourseId = C.CourseId
        WHERE Q.QuizId = @QuizId
          AND C.InstructorId = @InstructorId
          AND C.IsActive = 1
          AND Q.IsPublished = 0
      `);

    if (result.recordset.length === 0) {
      await transaction.rollback();

      return res.status(404).json({
        message:
          "Quiz not found, already published, or you do not own this quiz",
      });
    }

    const quiz = result.recordset[0];

    await logActivity(
      transaction,
      req.user.userId,
      "QUIZ_PUBLISHED",
      `Quiz published: ${quiz.Title}`,
      "Quiz",
      quiz.QuizId,
    );

    await transaction.commit();

    return res.status(200).json({
      message: "Quiz published successfully",
    });
  } catch (error) {
    if (transaction && transaction._aborted !== true) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Publish quiz rollback error:", rollbackError.message);
      }
    }

    console.error("Publish quiz error:", error.message);

    return res.status(500).json({
      message: "Failed to publish quiz",
    });
  }
});

// =====================================
// Get quiz by ID
// =====================================
router.get("/:quizId", async (req, res) => {
  try {
    const quizId = Number(req.params.quizId);

    if (!Number.isSafeInteger(quizId) || quizId <= 0) {
      return res.status(400).json({
        message: "Invalid quiz ID",
      });
    }

    const pool = await poolPromise;

    const request = pool.request().input("QuizId", sql.Int, quizId);

    let query;

    if (req.user.role === "Student") {
      request.input("StudentId", sql.Int, req.user.userId);

      query = `
        SELECT
          Q.QuizId,
          Q.CourseId,
          Q.Title,
          Q.Description,
          Q.DurationMinutes,
          Q.AllowMultipleAttempts,
          Q.IsPublished
        FROM Quizzes Q
        INNER JOIN Enrollments E
          ON Q.CourseId = E.CourseId
        INNER JOIN Courses C
          ON Q.CourseId = C.CourseId
        INNER JOIN Users U
          ON C.InstructorId = U.UserId
        INNER JOIN InstructorProfiles IP
          ON U.UserId = IP.UserId
        WHERE Q.QuizId = @QuizId
          AND E.StudentId = @StudentId
          AND Q.IsPublished = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
          AND C.IsActive = 1
          ${studentQuizAvailability}
      `;
    } else if (req.user.role === "Instructor") {
      if (!requireApprovedInstructor(req, res)) {
        return;
      }

      request.input("InstructorId", sql.Int, req.user.userId);

      query = `
        SELECT
          Q.QuizId,
          Q.CourseId,
          Q.Title,
          Q.Description,
          Q.DurationMinutes,
          Q.AllowMultipleAttempts,
          Q.IsPublished
        FROM Quizzes Q
        INNER JOIN Courses C
          ON Q.CourseId = C.CourseId
        WHERE Q.QuizId = @QuizId
          AND C.InstructorId = @InstructorId
          AND C.IsActive = 1
      `;
    } else {
      return res.status(403).json({
        message: "Access denied",
      });
    }

    const result = await request.query(query);

    if (result.recordset.length === 0) {
      return res.status(404).json({
        message: "Quiz not found or access denied",
      });
    }

    return res.status(200).json({
      quiz: result.recordset[0],
    });
  } catch (error) {
    console.error("Get quiz error:", error.message);

    return res.status(500).json({
      message: "Failed to get quiz",
    });
  }
});

module.exports = router;
