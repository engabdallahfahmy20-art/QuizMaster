const { sql, connectDatabase } = require("../../config/database");

class InstructorsRepository {
  async findAll() {
    const pool = await connectDatabase();

    const result = await pool.request().query(`
      SELECT
        U.UserId,
        U.FullName,
        U.Email,
        U.IsActive,
        U.CreatedAt,
        IP.College,
        IP.Department,
        IP.Specialization,
        IP.AcademicDegree,
        IP.PhoneNumber,
        IP.IsApproved,
        IP.ApprovedAt,
        IP.ApprovedBy
      FROM dbo.Users U
      INNER JOIN dbo.InstructorProfiles IP
        ON U.UserId = IP.UserId
      WHERE U.Role = 'Instructor'
      ORDER BY U.CreatedAt DESC
    `);

    return result.recordset;
  }

  async create(instructorData, adminId, passwordHash) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    await transaction.begin();

    try {
      const userResult = await new sql.Request(transaction)
        .input("FullName", sql.NVarChar(100), instructorData.fullName)
        .input("Email", sql.NVarChar(255), instructorData.email)
        .input("PasswordHash", sql.NVarChar(255), passwordHash).query(`
          INSERT INTO dbo.Users (
            FullName, Email, PasswordHash,
            Role, IsActive, CreatedAt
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
        .input("College", sql.NVarChar(150), instructorData.college)
        .input("Department", sql.NVarChar(150), instructorData.department)
        .input(
          "Specialization",
          sql.NVarChar(150),
          instructorData.specialization,
        )
        .input(
          "AcademicDegree",
          sql.NVarChar(100),
          instructorData.academicDegree,
        )
        .input("PhoneNumber", sql.NVarChar(30), instructorData.phoneNumber)
        .input("ApprovedBy", sql.Int, adminId).query(`
          INSERT INTO dbo.InstructorProfiles (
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

      await this.logActivity(transaction, {
        adminId,
        activityType: "INSTRUCTOR_CREATED",
        description: `Admin created instructor account: ${instructor.FullName}`,
        instructorId: instructor.UserId,
      });

      await transaction.commit();

      return instructor;
    } catch (error) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error(
          "Instructor transaction rollback failed:",
          rollbackError.message,
        );
      }

      throw error;
    }
  }

  async updateStatus(instructorId, isActive, adminId) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    await transaction.begin();

    try {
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
          FROM dbo.Users U
          WHERE U.UserId = @InstructorId
            AND U.Role = 'Instructor'
        `);

      if (!result.recordset.length) {
        await transaction.rollback();
        return null;
      }

      const instructor = result.recordset[0];

      await this.logActivity(transaction, {
        adminId,
        activityType: isActive
          ? "INSTRUCTOR_ACTIVATED"
          : "INSTRUCTOR_DEACTIVATED",
        description: `Admin ${isActive ? "activated" : "deactivated"} instructor: ${instructor.FullName}`,
        instructorId: instructor.UserId,
      });

      await transaction.commit();

      return instructor;
    } catch (error) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error(
          "Instructor transaction rollback failed:",
          rollbackError.message,
        );
      }

      throw error;
    }
  }

  async logActivity(transaction, data) {
    await new sql.Request(transaction)
      .input("AdminId", sql.Int, data.adminId)
      .input("ActivityType", sql.NVarChar(50), data.activityType)
      .input("Description", sql.NVarChar(500), data.description)
      .input("RelatedEntityType", sql.NVarChar(50), "Instructor")
      .input("RelatedEntityId", sql.Int, data.instructorId).query(`
        INSERT INTO dbo.AdminActivities (
          ActorUserId, ActorName, ActorRole,
          ActivityType, Description,
          RelatedEntityType, RelatedEntityId, CreatedAt
        )
        SELECT
          U.UserId, U.FullName, U.Role,
          @ActivityType, @Description,
          @RelatedEntityType, @RelatedEntityId,
          SYSUTCDATETIME()
        FROM dbo.Users U
        WHERE U.UserId = @AdminId
          AND U.Role = 'Admin'
      `);
  }
}

module.exports = InstructorsRepository;
