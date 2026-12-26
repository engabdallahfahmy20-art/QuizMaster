const { sql, connectDatabase } = require("../../config/database");

class CoursesRepository {
  async findByInstructorId(instructorId) {
    const pool = await connectDatabase();

    const result = await pool
      .request()
      .input("InstructorId", sql.Int, instructorId).query(`
        SELECT
          CourseId,
          CourseName,
          JoinCode,
          CreatedAt,
          IsActive
        FROM dbo.Courses
        WHERE InstructorId = @InstructorId
        ORDER BY CreatedAt DESC
      `);

    return result.recordset;
  }

  async create(courseData) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    await transaction.begin();

    try {
      const result = await transaction
        .request()
        .input("InstructorId", sql.Int, courseData.instructorId)
        .input("CourseName", sql.NVarChar(150), courseData.courseName)
        .input("JoinCode", sql.NVarChar(20), courseData.joinCode).query(`
          INSERT INTO dbo.Courses (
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

      await transaction
        .request()
        .input("ActorUserId", sql.Int, courseData.instructorId)
        .input("ActivityType", sql.NVarChar(50), "COURSE_CREATED")
        .input(
          "Description",
          sql.NVarChar(500),
          `New course created: ${course.CourseName}`,
        )
        .input("RelatedEntityType", sql.NVarChar(50), "Course")
        .input("RelatedEntityId", sql.Int, course.CourseId).query(`
          INSERT INTO dbo.AdminActivities (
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
          FROM dbo.Users
          WHERE UserId = @ActorUserId
        `);

      await transaction.commit();

      return course;
    } catch (error) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        error.rollbackError = rollbackError;
      }

      throw error;
    }
  }

  async findAllForAdmin() {
    const pool = await connectDatabase();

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
    FROM dbo.Courses C
    INNER JOIN dbo.Users U
      ON C.InstructorId = U.UserId
    LEFT JOIN dbo.Enrollments E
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

    return result.recordset;
  }

  async findAdminDetailsById(courseId) {
    const pool = await connectDatabase();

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
      FROM dbo.Courses C
      INNER JOIN dbo.Users U
        ON C.InstructorId = U.UserId
      WHERE C.CourseId = @CourseId
    `);

    if (courseResult.recordset.length === 0) {
      return null;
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
      FROM dbo.Enrollments E
      INNER JOIN dbo.Users U
        ON E.StudentId = U.UserId
      WHERE E.CourseId = @CourseId
      ORDER BY E.EnrolledAt DESC
    `);

    return {
      course: courseResult.recordset[0],
      students: studentsResult.recordset,
      studentsCount: studentsResult.recordset.length,
    };
  }

  async updateCourseStatus(courseId, isActive, actorUserId) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    await transaction.begin();

    try {
      const currentResult = await transaction
        .request()
        .input("CourseId", sql.Int, courseId).query(`
        SELECT
          CourseId,
          CourseName,
          IsActive
        FROM dbo.Courses WITH (UPDLOCK, HOLDLOCK)
        WHERE CourseId = @CourseId
      `);

      if (currentResult.recordset.length === 0) {
        await transaction.rollback();
        return null;
      }

      const currentCourse = currentResult.recordset[0];

      if (Boolean(currentCourse.IsActive) === isActive) {
        await transaction.commit();

        return {
          course: currentCourse,
          changed: false,
        };
      }

      const updateResult = await transaction
        .request()
        .input("CourseId", sql.Int, courseId)
        .input("IsActive", sql.Bit, isActive).query(`
        UPDATE dbo.Courses
        SET IsActive = @IsActive
        OUTPUT
          INSERTED.CourseId,
          INSERTED.CourseName,
          INSERTED.JoinCode,
          INSERTED.CreatedAt,
          INSERTED.IsActive
        WHERE CourseId = @CourseId
      `);

      const course = updateResult.recordset[0];

      const activityType = isActive ? "COURSE_ACTIVATED" : "COURSE_DEACTIVATED";

      const description = isActive
        ? `Course activated: ${course.CourseName}`
        : `Course deactivated: ${course.CourseName}`;

      await transaction
        .request()
        .input("ActorUserId", sql.Int, actorUserId)
        .input("ActivityType", sql.NVarChar(50), activityType)
        .input("Description", sql.NVarChar(500), description)
        .input("RelatedEntityType", sql.NVarChar(50), "Course")
        .input("RelatedEntityId", sql.Int, course.CourseId).query(`
        INSERT INTO dbo.AdminActivities (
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
        FROM dbo.Users
        WHERE UserId = @ActorUserId
      `);

      await transaction.commit();

      return {
        course,
        changed: true,
      };
    } catch (error) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        error.rollbackError = rollbackError;
      }

      throw error;
    }
  }

  async joinCourse(studentId, joinCode) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    await transaction.begin();

    try {
      const courseResult = await transaction
        .request()
        .input("JoinCode", sql.NVarChar(20), joinCode).query(`
        SELECT
          C.CourseId,
          C.CourseName
        FROM dbo.Courses C
        INNER JOIN dbo.Users U
          ON C.InstructorId = U.UserId
        INNER JOIN dbo.InstructorProfiles IP
          ON U.UserId = IP.UserId
        WHERE C.JoinCode = @JoinCode
          AND C.IsActive = 1
          AND U.IsActive = 1
          AND IP.IsApproved = 1
      `);

      if (courseResult.recordset.length === 0) {
        await transaction.rollback();
        return null;
      }

      const course = courseResult.recordset[0];

      await transaction
        .request()
        .input("StudentId", sql.Int, studentId)
        .input("CourseId", sql.Int, course.CourseId).query(`
        INSERT INTO dbo.Enrollments (
          StudentId,
          CourseId
        )
        VALUES (
          @StudentId,
          @CourseId
        )
      `);

      await transaction
        .request()
        .input("ActorUserId", sql.Int, studentId)
        .input("ActivityType", sql.NVarChar(50), "STUDENT_ENROLLED")
        .input(
          "Description",
          sql.NVarChar(500),
          `Student joined course: ${course.CourseName}`,
        )
        .input("RelatedEntityType", sql.NVarChar(50), "Course")
        .input("RelatedEntityId", sql.Int, course.CourseId).query(`
        INSERT INTO dbo.AdminActivities (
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
        FROM dbo.Users
        WHERE UserId = @ActorUserId
      `);

      await transaction.commit();

      return {
        courseId: course.CourseId,
        courseName: course.CourseName,
      };
    } catch (error) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        error.rollbackError = rollbackError;
      }

      throw error;
    }
  }

  async findAvailableCourses(role) {
    const pool = await connectDatabase();

    let query;

    if (role === "Admin") {
      query = `
        SELECT
          CourseId,
          CourseName,
          CreatedAt,
          IsActive
        FROM dbo.Courses
        ORDER BY CreatedAt DESC
      `;
    } else {
      query = `
        SELECT
          C.CourseId,
          C.CourseName,
          U.FullName AS InstructorName,
          C.CreatedAt
        FROM dbo.Courses C
        INNER JOIN dbo.Users U
          ON C.InstructorId = U.UserId
        INNER JOIN dbo.InstructorProfiles IP
          ON U.UserId = IP.UserId
        WHERE U.IsActive = 1
          AND IP.IsApproved = 1
          AND C.IsActive = 1
        ORDER BY C.CreatedAt DESC
      `;
    }

    const result = await pool.request().query(query);

    return result.recordset;
  }

  async findByStudentId(studentId) {
    const pool = await connectDatabase();

    const result = await pool.request().input("StudentId", sql.Int, studentId)
      .query(`
      SELECT
        C.CourseId,
        C.CourseName,
        U.FullName AS InstructorName
      FROM dbo.Courses C
      INNER JOIN dbo.Enrollments E
        ON C.CourseId = E.CourseId
      INNER JOIN dbo.Users U
        ON C.InstructorId = U.UserId
      INNER JOIN dbo.InstructorProfiles IP
        ON U.UserId = IP.UserId
      WHERE E.StudentId = @StudentId
        AND C.IsActive = 1
        AND U.IsActive = 1
        AND IP.IsApproved = 1
      ORDER BY E.EnrolledAt DESC
    `);

    return result.recordset;
  }

  async findStudentCourseDetails(courseId, studentId) {
    const pool = await connectDatabase();

    const result = await pool
      .request()
      .input("CourseId", sql.Int, courseId)
      .input("StudentId", sql.Int, studentId).query(`
      SELECT
        C.CourseId,
        C.CourseName,
        C.CreatedAt,
        U.FullName AS InstructorName
      FROM dbo.Courses C
      INNER JOIN dbo.Enrollments E
        ON C.CourseId = E.CourseId
      INNER JOIN dbo.Users U
        ON C.InstructorId = U.UserId
      INNER JOIN dbo.InstructorProfiles IP
        ON U.UserId = IP.UserId
      WHERE C.CourseId = @CourseId
        AND E.StudentId = @StudentId
        AND C.IsActive = 1
        AND U.IsActive = 1
        AND IP.IsApproved = 1
    `);

    return result.recordset[0] || null;
  }
}

module.exports = CoursesRepository;
