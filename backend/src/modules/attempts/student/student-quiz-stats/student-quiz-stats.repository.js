const { sql, connectDatabase } = require("../../../../config/database");

class StudentQuizStatsRepository {
  async countQuizzesTaken(studentId) {
    const pool = await connectDatabase();

    const result = await pool.request().input("StudentId", sql.Int, studentId)
      .query(`
        SELECT COUNT(DISTINCT QuizId) AS QuizzesTaken
        FROM Attempts
        WHERE StudentId = @StudentId
      `);

    return Number(result.recordset[0].QuizzesTaken);
  }
}

module.exports = StudentQuizStatsRepository;
