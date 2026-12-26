const { sql, connectDatabase } = require("../../config/database");

class UsersRepository {
  async findById(id) {
    const pool = await connectDatabase();

    const result = await pool.request().input("id", sql.Int, id).query(`
        SELECT
          UserId AS id,
          FullName AS name,
          Email AS email
        FROM dbo.Users
        WHERE UserId = @id
      `);

    return result.recordset[0] || null;
  }
}

module.exports = UsersRepository;
