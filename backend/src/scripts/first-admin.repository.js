const { sql, connectDatabase } = require("../config/database");

class FirstAdminRepository {
  async createFirstAdmin({ fullName, email, passwordHash }) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    await transaction.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);

    try {
      const lockResult = await new sql.Request(transaction)
        .input("resource", sql.NVarChar(255), "QuizMaster:FirstAdminCreation")
        .input("timeout", sql.Int, 10000).query(`
          DECLARE @result INT;

          EXEC @result = sys.sp_getapplock
            @Resource = @resource,
            @LockMode = 'Exclusive',
            @LockOwner = 'Transaction',
            @LockTimeout = @timeout;

          SELECT @result AS lockResult;
        `);

      const lockStatus = lockResult.recordset[0]?.lockResult;

      if (lockStatus === undefined || lockStatus < 0) {
        const error = new Error(
          `Could not acquire admin creation lock. SQL status: ${lockStatus}`,
        );

        error.code = "ADMIN_LOCK_FAILED";
        throw error;
      }

      const adminCheck = await new sql.Request(transaction).query(`
        SELECT TOP 1 UserId
        FROM dbo.Users WITH (UPDLOCK, HOLDLOCK)
        WHERE Role = 'Admin'
      `);

      if (adminCheck.recordset.length > 0) {
        const error = new Error("An administrator already exists.");
        error.code = "ADMIN_ALREADY_EXISTS";
        throw error;
      }

      const emailCheck = await new sql.Request(transaction).input(
        "email",
        sql.NVarChar(255),
        email,
      ).query(`
          SELECT TOP 1 UserId
          FROM dbo.Users
          WHERE Email = @email
        `);

      if (emailCheck.recordset.length > 0) {
        const error = new Error("Email already registered.");
        error.code = "EMAIL_ALREADY_EXISTS";
        throw error;
      }

      const result = await new sql.Request(transaction)
        .input("fullName", sql.NVarChar(100), fullName)
        .input("email", sql.NVarChar(255), email)
        .input("passwordHash", sql.NVarChar(255), passwordHash).query(`
          INSERT INTO dbo.Users (
            FullName,
            Email,
            PasswordHash,
            Role,
            IsActive,
            CreatedAt
          )
          OUTPUT
            INSERTED.UserId AS userId,
            INSERTED.FullName AS fullName,
            INSERTED.Email AS email,
            INSERTED.Role AS role
          VALUES (
            @fullName,
            @email,
            @passwordHash,
            'Admin',
            1,
            SYSUTCDATETIME()
          )
        `);

      await transaction.commit();
      return result.recordset[0];
    } catch (error) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Rollback failed:", rollbackError.message);
      }

      throw error;
    }
  }
}

module.exports = FirstAdminRepository;
