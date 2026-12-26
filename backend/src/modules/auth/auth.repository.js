const { sql, connectDatabase } = require("../../config/database");

class AuthRepository {
  async findByEmail(email) {
    const pool = await connectDatabase();

    const result = await pool.request().input("email", sql.NVarChar(255), email)
      .query(`
      SELECT TOP 1
        U.UserId AS id,
        U.FullName AS name,
        U.Email AS email,
        U.PasswordHash AS password,
        U.Role AS role,
        U.IsActive AS isActive,
        ISNULL(IP.IsApproved, 0) AS isApproved
      FROM dbo.Users U
      LEFT JOIN dbo.InstructorProfiles IP
        ON U.UserId = IP.UserId
      WHERE U.Email = @email
    `);

    return result.recordset[0] || null;
  }

  async createStudent(userData) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    await transaction.begin();

    try {
      const userResult = await new sql.Request(transaction)
        .input("name", sql.NVarChar(100), userData.fullName)
        .input("email", sql.NVarChar(255), userData.email)
        .input("password", sql.NVarChar(255), userData.password).query(`
          INSERT INTO dbo.Users (
            FullName,
            Email,
            PasswordHash,
            Role
          )
          OUTPUT
            INSERTED.UserId AS id,
            INSERTED.FullName AS name,
            INSERTED.Email AS email,
            INSERTED.Role AS role
          VALUES (
            @name,
            @email,
            @password,
            'Student'
          )
        `);

      const user = userResult.recordset[0];

      await new sql.Request(transaction)
        .input("userId", sql.Int, user.id)
        .input("age", sql.Int, userData.age)
        .input("academicYear", sql.NVarChar(50), userData.academicYear)
        .input("college", sql.NVarChar(150), userData.college)
        .input("department", sql.NVarChar(150), userData.department)
        .input("specialization", sql.NVarChar(150), userData.specialization)
        .input("phoneNumber", sql.NVarChar(30), userData.phoneNumber).query(`
          INSERT INTO dbo.StudentProfiles (
            UserId,
            Age,
            AcademicYear,
            College,
            Department,
            Specialization,
            PhoneNumber
          )
          VALUES (
            @userId,
            @age,
            @academicYear,
            @college,
            @department,
            @specialization,
            @phoneNumber
          )
        `);

      await new sql.Request(transaction)
        .input("userId", sql.Int, user.id)
        .input(
          "description",
          sql.NVarChar(500),
          `New student registered: ${user.name}`,
        ).query(`
          INSERT INTO dbo.AdminActivities (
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
            UserId,
            FullName,
            Role,
            'STUDENT_REGISTERED',
            @description,
            'Student',
            UserId,
            SYSUTCDATETIME()
          FROM dbo.Users
          WHERE UserId = @userId
        `);

      await transaction.commit();

      return user;
    } catch (error) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Registration rollback failed:", rollbackError.message);
      }

      throw error;
    }
  }
}

module.exports = AuthRepository;
