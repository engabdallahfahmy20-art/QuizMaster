const express = require("express");
const bcrypt = require("bcryptjs");
const { sql, poolPromise } = require("../db");

const router = express.Router();

// =====================================
// Admin Authorization
// =====================================
router.use((req, res, next) => {
  if (!req.user || req.user.role !== "Admin") {
    return res.status(403).json({
      message: "Admin access only",
    });
  }

  next();
});

// =====================================
// Activity Logger
// =====================================
async function logActivity({
  userId,
  activityType,
  description,
  relatedEntityType = null,
  relatedEntityId = null,
  transaction = null,
}) {
  const request = transaction
    ? new sql.Request(transaction)
    : (await poolPromise).request();

  await request
    .input("ActorUserId", sql.Int, userId)
    .input("ActivityType", sql.NVarChar(50), activityType)
    .input("Description", sql.NVarChar(500), description)
    .input("RelatedEntityType", sql.NVarChar(50), relatedEntityType)
    .input("RelatedEntityId", sql.Int, relatedEntityId).query(`
      INSERT INTO AdminActivities (
        ActorUserId,
        ActorName,
        ActorRole,
        ActivityType,
        Description,
        RelatedEntityType,
        RelatedEntityId,
        CreatedAt
      )
      SELECT
        U.UserId,
        U.FullName,
        U.Role,
        @ActivityType,
        @Description,
        @RelatedEntityType,
        @RelatedEntityId,
        SYSUTCDATETIME()
      FROM Users U
      WHERE U.UserId = @ActorUserId
    `);
}

// =====================================
// Dashboard Statistics
// GET /api/admin/dashboard
// =====================================
router.get("/dashboard", async (req, res) => {
  try {
    const pool = await poolPromise;

    const result = await pool.request().query(`
      SELECT
        (SELECT COUNT(*)
         FROM Quizzes) AS TotalQuizzes,

        (SELECT COUNT(*)
         FROM Users
         WHERE Role = 'Student') AS TotalStudents,

        (
          SELECT AVG(
            CAST(A.Score AS FLOAT) /
            NULLIF(Q.TotalPoints, 0) * 100
          )
          FROM Attempts A
          INNER JOIN (
            SELECT
              QuizId,
              SUM(CAST(Points AS FLOAT)) AS TotalPoints
            FROM Questions
            GROUP BY QuizId
          ) Q ON Q.QuizId = A.QuizId
          WHERE A.IsSubmitted = 1
            AND Q.TotalPoints > 0
            AND NOT EXISTS (
              SELECT 1
              FROM AttemptAnswers AA
              INNER JOIN Questions QQ
                ON QQ.QuestionId = AA.QuestionId
              WHERE AA.AttemptId = A.AttemptId
                AND QQ.QuestionType = 'Essay'
                AND (AA.IsGraded = 0 OR AA.IsGraded IS NULL)
            )
        ) AS AverageSuccessRate
    `);

    const stats = result.recordset[0];

    const activitiesResult = await pool.request().query(`
      SELECT TOP 10
        ActivityId,
        ActorUserId,
        ActorName,
        ActorRole,
        ActivityType,
        Description,
        RelatedEntityType,
        RelatedEntityId,
        CreatedAt
      FROM AdminActivities
      ORDER BY CreatedAt DESC, ActivityId DESC
    `);

    return res.json({
      stats: {
        totalQuizzes: stats.TotalQuizzes || 0,
        totalStudents: stats.TotalStudents || 0,
        averageSuccessRate:
          stats.AverageSuccessRate == null
            ? 0
            : Number(stats.AverageSuccessRate.toFixed(2)),
      },
      recentActivities: activitiesResult.recordset,
    });
  } catch (error) {
    console.error("Get admin dashboard error:", error);

    return res.status(500).json({
      message: "Server error while retrieving dashboard",
    });
  }
});

// =====================================
// Get All Activities
// GET /api/admin/activities?page=1&limit=20
// =====================================
router.get("/activities", async (req, res) => {
  try {
    const page = Math.max(1, Number.parseInt(req.query.page, 10) || 1);
    const limit = Math.min(
      100,
      Math.max(1, Number.parseInt(req.query.limit, 10) || 20),
    );

    const offset = (page - 1) * limit;
    const pool = await poolPromise;

    const result = await pool
      .request()
      .input("Offset", sql.Int, offset)
      .input("Limit", sql.Int, limit).query(`
        SELECT
          ActivityId,
          ActorUserId,
          ActorName,
          ActorRole,
          ActivityType,
          Description,
          RelatedEntityType,
          RelatedEntityId,
          CreatedAt
        FROM AdminActivities
        ORDER BY CreatedAt DESC, ActivityId DESC
        OFFSET @Offset ROWS
        FETCH NEXT @Limit ROWS ONLY;

        SELECT COUNT(*) AS TotalCount
        FROM AdminActivities;
      `);

    const activities = result.recordsets[0];
    const totalCount = result.recordsets[1][0].TotalCount;

    return res.json({
      activities,
      pagination: {
        page,
        limit,
        totalCount,
        totalPages: Math.ceil(totalCount / limit),
      },
    });
  } catch (error) {
    console.error("Get admin activities error:", error);

    return res.status(500).json({
      message: "Server error while retrieving activities",
    });
  }
});

// =====================================
// Get All Instructors
// GET /api/admin/instructors
// =====================================
router.get("/instructors", async (req, res) => {
  try {
    const pool = await poolPromise;

    const result = await pool.request().query(`
      SELECT
        U.UserId, U.FullName, U.Email, U.IsActive, U.CreatedAt,
        IP.College, IP.Department, IP.Specialization,
        IP.AcademicDegree, IP.PhoneNumber,
        IP.IsApproved, IP.ApprovedAt, IP.ApprovedBy
      FROM Users U
      INNER JOIN InstructorProfiles IP ON U.UserId = IP.UserId
      WHERE U.Role = 'Instructor'
      ORDER BY U.CreatedAt DESC
    `);

    return res.json({ instructors: result.recordset });
  } catch (error) {
    console.error("Get instructors error:", error.message);
    return res.status(500).json({
      message: "Server error while retrieving instructors",
    });
  }
});

// =====================================
// Create Instructor Account
// POST /api/admin/instructors
// =====================================
router.post("/instructors", async (req, res) => {
  let transaction;

  try {
    const {
      fullName,
      email,
      password,
      college,
      department,
      specialization,
      academicDegree,
      phoneNumber,
    } = req.body;

    if (
      typeof fullName !== "string" ||
      typeof email !== "string" ||
      typeof password !== "string"
    ) {
      return res.status(400).json({
        message: "Full name, email and password are required",
      });
    }

    const cleanName = fullName.trim();
    const cleanEmail = email.trim().toLowerCase();

    if (!cleanName || cleanName.length > 100) {
      return res.status(400).json({
        message: "Full name must be between 1 and 100 characters",
      });
    }

    if (
      cleanEmail.length > 255 ||
      !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(cleanEmail)
    ) {
      return res.status(400).json({
        message: "Please enter a valid email address",
      });
    }

    if (password.length < 8) {
      return res.status(400).json({
        message: "Password must be at least 8 characters",
      });
    }

    const optionalFields = [
      { value: college, name: "College", max: 150 },
      { value: department, name: "Department", max: 150 },
      { value: specialization, name: "Specialization", max: 150 },
      { value: academicDegree, name: "Academic degree", max: 100 },
      { value: phoneNumber, name: "Phone number", max: 30 },
    ];

    for (const field of optionalFields) {
      if (field.value != null && typeof field.value !== "string") {
        return res.status(400).json({
          message: `${field.name} must be text`,
        });
      }

      if (
        typeof field.value === "string" &&
        field.value.trim().length > field.max
      ) {
        return res.status(400).json({
          message: `${field.name} must not exceed ${field.max} characters`,
        });
      }
    }

    const cleanCollege = college?.trim() || null;
    const cleanDepartment = department?.trim() || null;
    const cleanSpecialization = specialization?.trim() || null;
    const cleanAcademicDegree = academicDegree?.trim() || null;
    const cleanPhoneNumber = phoneNumber?.trim() || null;

    const passwordHash = await bcrypt.hash(password, 10);
    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin();

    const userResult = await new sql.Request(transaction)
      .input("FullName", sql.NVarChar(100), cleanName)
      .input("Email", sql.NVarChar(255), cleanEmail)
      .input("PasswordHash", sql.NVarChar(255), passwordHash).query(`
        INSERT INTO Users (
          FullName, Email, PasswordHash, Role, IsActive, CreatedAt
        )
        OUTPUT
          INSERTED.UserId,
          INSERTED.FullName,
          INSERTED.Email,
          INSERTED.Role,
          INSERTED.IsActive
        VALUES (
          @FullName, @Email, @PasswordHash,
          'Instructor', 1, SYSUTCDATETIME()
        )
      `);

    const instructor = userResult.recordset[0];

    await new sql.Request(transaction)
      .input("UserId", sql.Int, instructor.UserId)
      .input("College", sql.NVarChar(150), cleanCollege)
      .input("Department", sql.NVarChar(150), cleanDepartment)
      .input("Specialization", sql.NVarChar(150), cleanSpecialization)
      .input("AcademicDegree", sql.NVarChar(100), cleanAcademicDegree)
      .input("PhoneNumber", sql.NVarChar(30), cleanPhoneNumber)
      .input("ApprovedBy", sql.Int, req.user.userId).query(`
        INSERT INTO InstructorProfiles (
          UserId, College, Department, Specialization,
          AcademicDegree, PhoneNumber, IsApproved,
          ApprovedAt, ApprovedBy
        )
        VALUES (
          @UserId, @College, @Department, @Specialization,
          @AcademicDegree, @PhoneNumber, 1,
          SYSUTCDATETIME(), @ApprovedBy
        )
      `);

    await logActivity({
      userId: req.user.userId,
      activityType: "INSTRUCTOR_CREATED",
      description: `Admin created instructor account: ${cleanName}`,
      relatedEntityType: "Instructor",
      relatedEntityId: instructor.UserId,
      transaction,
    });

    await transaction.commit();
    transaction = null;

    return res.status(201).json({
      message: "Instructor account created and approved successfully",
      instructor,
    });
  } catch (error) {
    if (transaction) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Rollback error:", rollbackError.message);
      }
    }

    if (error.number === 2601 || error.number === 2627) {
      return res.status(409).json({
        message: "Email is already registered",
      });
    }

    console.error("Create instructor error:", error);
    return res.status(500).json({
      message: "Server error while creating instructor",
    });
  }
});

// =====================================
// Activate / Deactivate Instructor
// PATCH /api/admin/instructors/:instructorId/status
// =====================================
router.patch("/instructors/:instructorId/status", async (req, res) => {
  let transaction;

  try {
    const instructorId = Number(req.params.instructorId);
    const { isActive } = req.body;

    if (!Number.isSafeInteger(instructorId) || instructorId <= 0) {
      return res.status(400).json({
        message: "Invalid instructor ID",
      });
    }

    if (typeof isActive !== "boolean") {
      return res.status(400).json({
        message: "isActive must be true or false",
      });
    }

    const pool = await poolPromise;
    transaction = new sql.Transaction(pool);
    await transaction.begin();

    const result = await new sql.Request(transaction)
      .input("InstructorId", sql.Int, instructorId)
      .input("IsActive", sql.Bit, isActive).query(`
        UPDATE U
        SET IsActive = @IsActive
        OUTPUT
          INSERTED.UserId,
          INSERTED.FullName,
          INSERTED.Email,
          INSERTED.IsActive
        FROM Users U
        WHERE U.UserId = @InstructorId
          AND U.Role = 'Instructor'
      `);

    if (result.recordset.length === 0) {
      await transaction.rollback();
      transaction = null;

      return res.status(404).json({
        message: "Instructor not found",
      });
    }

    const instructor = result.recordset[0];

    await logActivity({
      userId: req.user.userId,
      activityType: isActive
        ? "INSTRUCTOR_ACTIVATED"
        : "INSTRUCTOR_DEACTIVATED",
      description: `Admin ${isActive ? "activated" : "deactivated"} instructor: ${instructor.FullName}`,
      relatedEntityType: "Instructor",
      relatedEntityId: instructor.UserId,
      transaction,
    });

    await transaction.commit();
    transaction = null;

    return res.json({
      message: isActive
        ? "Instructor activated successfully"
        : "Instructor deactivated successfully",
      instructor,
    });
  } catch (error) {
    if (transaction) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Rollback error:", rollbackError.message);
      }
    }

    console.error("Update instructor status error:", error);
    return res.status(500).json({
      message: "Server error while updating instructor status",
    });
  }
});

// =====================================
// Get All Students + Search
// GET /api/admin/students?search=
// =====================================
router.get("/students", async (req, res) => {
  try {
    const search =
      typeof req.query.search === "string" ? req.query.search.trim() : "";

    const pool = await poolPromise;

    const request = pool
      .request()
      .input("Search", sql.NVarChar(255), `%${search}%`);

    const result = await request.query(`
      SELECT
        U.UserId,
        U.FullName,
        U.Email,
        U.IsActive,
        U.CreatedAt,
        SP.Age,
        SP.AcademicYear,
        SP.College,
        SP.Department,
        SP.Specialization,
        SP.PhoneNumber
      FROM Users U
      INNER JOIN StudentProfiles SP
        ON U.UserId = SP.UserId
      WHERE U.Role = 'Student'
        AND (
          @Search = '%%'
          OR U.FullName LIKE @Search
          OR U.Email LIKE @Search
        )
      ORDER BY U.CreatedAt DESC
    `);

    return res.json({
      students: result.recordset,
      count: result.recordset.length,
    });
  } catch (error) {
    console.error("Get students error:", error.message);
    return res.status(500).json({
      message: "Server error while retrieving students",
    });
  }
});

// =====================================
// Activate / Deactivate Student
// PATCH /api/admin/students/:studentId/status
// =====================================
router.patch("/students/:studentId/status", async (req, res) => {
  let transaction;

  try {
    const studentId = Number(req.params.studentId);
    const { isActive } = req.body;

    if (!Number.isSafeInteger(studentId) || studentId <= 0) {
      return res.status(400).json({
        message: "Invalid student ID",
      });
    }

    if (typeof isActive !== "boolean") {
      return res.status(400).json({
        message: "isActive must be true or false",
      });
    }

    const pool = await poolPromise;
    transaction = new sql.Transaction(pool);
    await transaction.begin();

    const result = await new sql.Request(transaction)
      .input("StudentId", sql.Int, studentId)
      .input("IsActive", sql.Bit, isActive).query(`
        UPDATE U
        SET IsActive = @IsActive
        OUTPUT
          INSERTED.UserId,
          INSERTED.FullName,
          INSERTED.Email,
          INSERTED.IsActive
        FROM Users U
        WHERE U.UserId = @StudentId
          AND U.Role = 'Student'
      `);

    if (result.recordset.length === 0) {
      await transaction.rollback();
      transaction = null;

      return res.status(404).json({
        message: "Student not found",
      });
    }

    const student = result.recordset[0];

    await logActivity({
      userId: req.user.userId,
      activityType: isActive ? "STUDENT_ACTIVATED" : "STUDENT_DEACTIVATED",
      description: `Admin ${isActive ? "activated" : "deactivated"} student: ${student.FullName}`,
      relatedEntityType: "Student",
      relatedEntityId: student.UserId,
      transaction,
    });

    await transaction.commit();
    transaction = null;

    return res.json({
      message: isActive
        ? "Student activated successfully"
        : "Student deactivated successfully",
      student,
    });
  } catch (error) {
    if (transaction) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Rollback error:", rollbackError.message);
      }
    }

    console.error("Update student status error:", error);
    return res.status(500).json({
      message: "Server error while updating student status",
    });
  }
});

// =====================================
// Get All Courses
// GET /api/admin/courses
// =====================================
router.get("/courses", async (req, res) => {
  try {
    const pool = await poolPromise;

    const result = await pool.request().query(`
      SELECT
        C.CourseId,
        C.CourseName,
        C.JoinCode,
        C.CreatedAt,
        C.InstructorId,
        U.FullName AS InstructorName,
        U.Email AS InstructorEmail,
        COUNT(E.StudentId) AS StudentCount
      FROM Courses C
      INNER JOIN Users U
        ON C.InstructorId = U.UserId
      LEFT JOIN Enrollments E
        ON C.CourseId = E.CourseId
      GROUP BY
        C.CourseId,
        C.CourseName,
        C.JoinCode,
        C.CreatedAt,
        C.InstructorId,
        U.FullName,
        U.Email
      ORDER BY C.CreatedAt DESC
    `);

    return res.json({
      courses: result.recordset,
      count: result.recordset.length,
    });
  } catch (error) {
    console.error("Get admin courses error:", error.message);

    return res.status(500).json({
      message: "Server error while retrieving courses",
    });
  }
});

module.exports = router;
