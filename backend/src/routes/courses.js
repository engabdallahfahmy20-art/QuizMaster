const express = require("express");
const router = express.Router();

const { sql, poolPromise } = require("../db");

// =====================================
// Helper: Check approved instructor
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
// Helper: Check admin
// =====================================
function requireAdmin(req, res) {
  if (!req.user || req.user.role !== "Admin") {
    res.status(403).json({
      message: "Only admins can access this resource",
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

// =====================================
// Helper: Validate course ID
// =====================================
function getValidCourseId(req, res) {
  const courseId = Number(req.params.courseId);

  if (!Number.isSafeInteger(courseId) || courseId <= 0) {
    res.status(400).json({
      message: "Invalid course ID",
    });
    return null;
  }

  return courseId;
}

// =====================================
// Helper: Activate / Deactivate course
// =====================================
async function updateCourseStatus(req, res, isActive) {
  let transaction;

  try {
    if (!requireAdmin(req, res)) {
      return;
    }

    const courseId = getValidCourseId(req, res);

    if (!courseId) {
      return;
    }

    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin();

    const courseResult = await transaction
      .request()
      .input("CourseId", sql.Int, courseId).query(`
        SELECT CourseId, CourseName, IsActive
        FROM Courses WITH (UPDLOCK, HOLDLOCK)
        WHERE CourseId = @CourseId
      `);

    if (courseResult.recordset.length === 0) {
      await transaction.rollback();

      return res.status(404).json({
        message: "Course not found",
      });
    }

    const course = courseResult.recordset[0];

    if (Boolean(course.IsActive) === isActive) {
      await transaction.commit();

      return res.status(200).json({
        message: isActive
          ? "Course is already active"
          : "Course is already inactive",
        course: {
          CourseId: course.CourseId,
          CourseName: course.CourseName,
          IsActive: course.IsActive,
        },
      });
    }

    const updated = await transaction
      .request()
      .input("CourseId", sql.Int, courseId)
      .input("IsActive", sql.Bit, isActive).query(`
        UPDATE Courses
        SET IsActive = @IsActive
        OUTPUT
          INSERTED.CourseId,
          INSERTED.CourseName,
          INSERTED.IsActive
        WHERE CourseId = @CourseId
      `);

    const updatedCourse = updated.recordset[0];

    await logActivity(
      transaction,
      req.user.userId,
      isActive ? "COURSE_ACTIVATED" : "COURSE_DEACTIVATED",
      `${isActive ? "Course activated" : "Course deactivated"}: ${updatedCourse.CourseName}`,
      "Course",
      courseId,
    );

    await transaction.commit();

    return res.status(200).json({
      message: isActive
        ? "Course activated successfully"
        : "Course deactivated successfully",
      course: updatedCourse,
    });
  } catch (error) {
    if (transaction && transaction._aborted !== true) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error(
          "Update course status rollback error:",
          rollbackError.message,
        );
      }
    }

    console.error("Update course status error:", error.message);

    return res.status(500).json({
      message: "Failed to update course status",
    });
  }
}

// =====================================
// Admin: Get all courses with instructor
// and enrolled students count
// =====================================
router.get("/admin/all", async (req, res) => {
  try {
    if (!requireAdmin(req, res)) {
      return;
    }

    const pool = await poolPromise;

    const result = await pool.request().query(`
      SELECT
        C.CourseId,
        C.CourseName,
        C.JoinCode,
        C.CreatedAt,
        C.IsActive,
        U.UserId AS InstructorId,
        U.FullName AS InstructorName,
        U.Email AS InstructorEmail,
        COUNT(E.StudentId) AS StudentsCount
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
        C.IsActive,
        U.UserId,
        U.FullName,
        U.Email
      ORDER BY C.CreatedAt DESC
    `);

    return res.status(200).json({
      courses: result.recordset,
    });
  } catch (error) {
    console.error("Admin get all courses error:", error.message);

    return res.status(500).json({
      message: "Failed to get courses",
    });
  }
});

// =====================================
// Admin: Get course details and students
// =====================================
router.get("/admin/:courseId", async (req, res) => {
  try {
    if (!requireAdmin(req, res)) {
      return;
    }

    const courseId = getValidCourseId(req, res);

    if (!courseId) {
      return;
    }

    const pool = await poolPromise;

    const courseResult = await pool
      .request()
      .input("CourseId", sql.Int, courseId).query(`
        SELECT
          C.CourseId,
          C.CourseName,
          C.JoinCode,
          C.CreatedAt,
          C.IsActive,
          U.UserId AS InstructorId,
          U.FullName AS InstructorName,
          U.Email AS InstructorEmail
        FROM Courses C
        INNER JOIN Users U
          ON C.InstructorId = U.UserId
        WHERE C.CourseId = @CourseId
      `);

    if (courseResult.recordset.length === 0) {
      return res.status(404).json({
        message: "Course not found",
      });
    }

    const studentsResult = await pool
      .request()
      .input("CourseId", sql.Int, courseId).query(`
        SELECT
          U.UserId AS StudentId,
          U.FullName,
          U.Email,
          U.IsActive AS StudentIsActive,
          E.EnrolledAt
        FROM Enrollments E
        INNER JOIN Users U
          ON E.StudentId = U.UserId
        WHERE E.CourseId = @CourseId
        ORDER BY E.EnrolledAt DESC
      `);

    return res.status(200).json({
      course: courseResult.recordset[0],
      students: studentsResult.recordset,
      studentsCount: studentsResult.recordset.length,
    });
  } catch (error) {
    console.error("Admin get course details error:", error.message);

    return res.status(500).json({
      message: "Failed to get course details",
    });
  }
});

// =====================================
// Admin: Activate course
// =====================================
router.patch("/admin/:courseId/activate", async (req, res) => {
  return updateCourseStatus(req, res, true);
});

// =====================================
// Admin: Deactivate course
// =====================================
router.patch("/admin/:courseId/deactivate", async (req, res) => {
  return updateCourseStatus(req, res, false);
});

// =====================================
// Get all available courses
// =====================================
router.get("/", async (req, res) => {
  try {
    const pool = await poolPromise;

    let query = `
        SELECT
          C.CourseId,
          C.CourseName,
          U.FullName AS InstructorName,
          C.CreatedAt
        FROM Courses C
        INNER JOIN Users U
          ON C.InstructorId = U.UserId
        INNER JOIN InstructorProfiles IP
          ON U.UserId = IP.UserId
        WHERE U.IsActive = 1
          AND IP.IsApproved = 1
          AND C.IsActive = 1
          ORDER BY C.CreatedAt DESC
      `;

    if (req.user.role === "Admin") {
      query = `
        SELECT CourseId, CourseName, CreatedAt, IsActive
        FROM Courses
        ORDER BY CreatedAt DESC
      `;
    }

    const result = await pool.request().query(query);

    return res.status(200).json({
      courses: result.recordset,
    });
  } catch (error) {
    console.error("Get courses error:", error.message);

    return res.status(500).json({
      message: "Failed to get courses",
    });
  }
});

// =====================================
// Create a new course
// =====================================
router.post("/", async (req, res) => {
  let transaction;

  try {
    if (!requireApprovedInstructor(req, res)) {
      return;
    }

    const { courseName, joinCode } = req.body;

    if (typeof courseName !== "string" || typeof joinCode !== "string") {
      return res.status(400).json({
        message: "Course name and join code are required",
      });
    }

    const cleanCourseName = courseName.trim();
    const cleanJoinCode = joinCode.trim();

    if (
      !cleanCourseName ||
      cleanCourseName.length > 150 ||
      !cleanJoinCode ||
      cleanJoinCode.length > 20
    ) {
      return res.status(400).json({
        message: "Invalid course name or join code length",
      });
    }

    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin();

    const result = await transaction
      .request()
      .input("InstructorId", sql.Int, req.user.userId)
      .input("CourseName", sql.NVarChar(150), cleanCourseName)
      .input("JoinCode", sql.NVarChar(20), cleanJoinCode).query(`
        INSERT INTO Courses (
          InstructorId,
          CourseName,
          JoinCode
        )
        OUTPUT
          INSERTED.CourseId,
          INSERTED.CourseName,
          INSERTED.JoinCode,
          INSERTED.CreatedAt,
          INSERTED.IsActive
        VALUES (
          @InstructorId,
          @CourseName,
          @JoinCode
        )
      `);

    const course = result.recordset[0];

    await logActivity(
      transaction,
      req.user.userId,
      "COURSE_CREATED",
      `New course created: ${course.CourseName}`,
      "Course",
      course.CourseId,
    );

    await transaction.commit();

    return res.status(201).json({
      message: "Course created successfully",
      course,
    });
  } catch (error) {
    if (transaction && transaction._aborted !== true) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Create course rollback error:", rollbackError.message);
      }
    }

    if (error.number === 2601 || error.number === 2627) {
      return res.status(409).json({
        message: "Join code is already in use",
      });
    }

    console.error("Create course error:", error.message);

    return res.status(500).json({
      message: "Failed to create course",
    });
  }
});

// =====================================
// Student joins a course
// =====================================
router.post("/join", async (req, res) => {
  let transaction;

  try {
    if (req.user.role !== "Student") {
      return res.status(403).json({
        message: "Only students can join courses",
      });
    }

    const { joinCode } = req.body;

    if (
      typeof joinCode !== "string" ||
      !joinCode.trim() ||
      joinCode.trim().length > 20
    ) {
      return res.status(400).json({
        message: "Valid join code is required",
      });
    }

    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin();

    const course = await transaction
      .request()
      .input("JoinCode", sql.NVarChar(20), joinCode.trim()).query(`
        SELECT C.CourseId, C.CourseName
        FROM Courses C
        INNER JOIN Users U
          ON C.InstructorId = U.UserId
        INNER JOIN InstructorProfiles IP
          ON U.UserId = IP.UserId
        WHERE C.JoinCode = @JoinCode
          AND C.IsActive = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
      `);

    if (course.recordset.length === 0) {
      await transaction.rollback();

      return res.status(404).json({
        message: "Invalid join code or course unavailable",
      });
    }

    const courseId = course.recordset[0].CourseId;
    const courseName = course.recordset[0].CourseName;

    await transaction
      .request()
      .input("StudentId", sql.Int, req.user.userId)
      .input("CourseId", sql.Int, courseId).query(`
        INSERT INTO Enrollments (
          StudentId,
          CourseId
        )
        VALUES (
          @StudentId,
          @CourseId
        )
      `);

    await logActivity(
      transaction,
      req.user.userId,
      "STUDENT_ENROLLED",
      `Student joined course: ${courseName}`,
      "Course",
      courseId,
    );

    await transaction.commit();

    return res.status(201).json({
      message: "Joined course successfully",
    });
  } catch (error) {
    if (transaction && transaction._aborted !== true) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Join course rollback error:", rollbackError.message);
      }
    }

    if (error.number === 2601 || error.number === 2627) {
      return res.status(409).json({
        message: "You are already enrolled in this course",
      });
    }

    console.error("Join course error:", error.message);

    return res.status(500).json({
      message: "Failed to join course",
    });
  }
});

// =====================================
// Get courses enrolled by the student
// =====================================
router.get("/student/my-courses", async (req, res) => {
  try {
    if (req.user.role !== "Student") {
      return res.status(403).json({
        message: "Only students can view enrolled courses",
      });
    }

    const pool = await poolPromise;

    const result = await pool
      .request()
      .input("StudentId", sql.Int, req.user.userId).query(`
        SELECT
        C.CourseId,
        C.CourseName,
        U.FullName AS InstructorName
        FROM Courses C
        INNER JOIN Enrollments E
        ON C.CourseId = E.CourseId
        INNER JOIN Users U
        ON C.InstructorId = U.UserId
        INNER JOIN InstructorProfiles IP
        ON U.UserId = IP.UserId
        WHERE E.StudentId = @StudentId
          AND C.IsActive = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
          ORDER BY E.EnrolledAt DESC
      `);

    return res.status(200).json({
      courses: result.recordset,
    });
  } catch (error) {
    console.error("Get student courses error:", error.message);

    return res.status(500).json({
      message: "Failed to get student courses",
    });
  }
});

// =====================================
// Get courses created by the instructor
// =====================================
router.get("/instructor/my-courses", async (req, res) => {
  try {
    if (!requireApprovedInstructor(req, res)) {
      return;
    }

    const pool = await poolPromise;

    const result = await pool
      .request()
      .input("InstructorId", sql.Int, req.user.userId).query(`
        SELECT
          CourseId,
          CourseName,
          JoinCode,
          CreatedAt,
          IsActive
        FROM Courses
        WHERE InstructorId = @InstructorId
        ORDER BY CreatedAt DESC
      `);

    return res.status(200).json({
      courses: result.recordset,
    });
  } catch (error) {
    console.error("Get instructor courses error:", error.message);

    return res.status(500).json({
      message: "Failed to get instructor courses",
    });
  }
});

// =====================================
// Get course details for an enrolled student
// =====================================
router.get("/:courseId", async (req, res) => {
  try {
    if (req.user.role !== "Student") {
      return res.status(403).json({
        message: "Only students can view course details",
      });
    }

    const courseId = Number(req.params.courseId);

    if (!Number.isSafeInteger(courseId) || courseId <= 0) {
      return res.status(400).json({
        message: "Invalid course ID",
      });
    }

    const pool = await poolPromise;

    const result = await pool
      .request()
      .input("CourseId", sql.Int, courseId)
      .input("StudentId", sql.Int, req.user.userId).query(`
        SELECT
          C.CourseId,
          C.CourseName,
          C.CreatedAt,
          U.FullName AS InstructorName
        FROM Courses C
        INNER JOIN Enrollments E
          ON C.CourseId = E.CourseId
        INNER JOIN Users U
          ON C.InstructorId = U.UserId
        INNER JOIN InstructorProfiles IP
          ON U.UserId = IP.UserId
        WHERE C.CourseId = @CourseId
          AND E.StudentId = @StudentId
          AND C.IsActive = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
      `);

    if (result.recordset.length === 0) {
      return res.status(404).json({
        message: "Course not found or you are not enrolled",
      });
    }

    return res.status(200).json({
      course: result.recordset[0],
    });
  } catch (error) {
    console.error("Get course details error:", error.message);

    return res.status(500).json({
      message: "Failed to get course details",
    });
  }
});

module.exports = router;
