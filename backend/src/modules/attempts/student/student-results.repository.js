const { sql, connectDatabase } = require("../../../config/database");
class StudentResultsRepository {
  async findByStudentId(studentId) {
    const pool = await connectDatabase();

    const result = await pool.request().input("StudentId", sql.Int, studentId)
      .query(`
        SELECT
          A.AttemptId,
          Q.QuizId,
          Q.Title,
          C.CourseName,

          CASE
            WHEN A.GradingStatus = 'Pending' THEN NULL
            ELSE A.Score
          END AS Score,

          ISNULL((
            SELECT SUM(QU.Points)
            FROM Questions QU
            WHERE QU.QuizId = Q.QuizId
          ), 0) AS TotalPoints,

          A.GradingStatus,
          A.IsViolation,
          A.ViolationReason,
          A.StartedAt,
          A.SubmittedAt

        FROM Attempts A
        INNER JOIN Quizzes Q
          ON A.QuizId = Q.QuizId
        INNER JOIN Courses C
          ON Q.CourseId = C.CourseId

        WHERE A.StudentId = @StudentId
          AND A.IsSubmitted = 1

        ORDER BY A.StartedAt DESC, A.AttemptId DESC
      `);

    return result.recordset;
  }
}

module.exports = StudentResultsRepository;
