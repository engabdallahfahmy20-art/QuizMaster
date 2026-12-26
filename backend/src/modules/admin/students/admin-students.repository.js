const { sql, connectDatabase } = require("../../../config/database");

class AdminStudentsRepository {
  async findAll(search = "") {
    const pool = await connectDatabase();

    const result = await pool
      .request()
      .input("Search", sql.NVarChar(255), `%${search}%`).query(`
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
        FROM dbo.Users U
        INNER JOIN dbo.StudentProfiles SP
          ON U.UserId = SP.UserId
        WHERE U.Role = 'Student'
          AND (
            @Search = '%%'
            OR U.FullName LIKE @Search
            OR U.Email LIKE @Search
          )
        ORDER BY U.CreatedAt DESC
      `);

    return result.recordset;
  }

  async updateStatus(studentId, isActive, adminId) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    await transaction.begin();

    try {
      const result = await new sql.Request(transaction)
        .input("StudentId", sql.Int, studentId)
        .input("IsActive", sql.Bit, isActive).query(`
          UPDATE dbo.Users
          SET IsActive = @IsActive
          OUTPUT
            INSERTED.UserId,
            INSERTED.FullName,
            INSERTED.Email,
            INSERTED.IsActive
          WHERE UserId = @StudentId
            AND Role = 'Student'
        `);

      if (!result.recordset.length) {
        await transaction.rollback();
        return null;
      }

      const student = result.recordset[0];

      await new sql.Request(transaction)
        .input("AdminId", sql.Int, adminId)
        .input(
          "ActivityType",
          sql.NVarChar(50),
          isActive ? "STUDENT_ACTIVATED" : "STUDENT_DEACTIVATED",
        )
        .input(
          "Description",
          sql.NVarChar(500),
          `Admin ${isActive ? "activated" : "deactivated"} student: ${student.FullName}`,
        )
        .input("StudentId", sql.Int, student.UserId).query(`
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
            'Student',
            @StudentId
          FROM dbo.Users
          WHERE UserId = @AdminId
            AND Role = 'Admin'
        `);

      await transaction.commit();
      return student;
    } catch (error) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        error.rollbackError = rollbackError;
      }

      throw error;
    }
  }
}

module.exports = AdminStudentsRepository;
