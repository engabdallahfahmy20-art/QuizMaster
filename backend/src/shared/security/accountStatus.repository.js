const { sql, connectDatabase } = require("../../config/database");

class AccountStatusRepository {
  async findById(userId) {
    const pool = await connectDatabase();

    const result = await pool.request().input("userId", sql.Int, userId).query(`
        SELECT
          U.UserId AS id,
          U.Role AS role,
          U.IsActive AS isActive,
          ISNULL(IP.IsApproved, 0) AS isApproved
        FROM dbo.Users U
        LEFT JOIN dbo.InstructorProfiles IP
          ON U.UserId = IP.UserId
        WHERE U.UserId = @userId
      `);

    return result.recordset[0] || null;
  }
}

module.exports = AccountStatusRepository;
