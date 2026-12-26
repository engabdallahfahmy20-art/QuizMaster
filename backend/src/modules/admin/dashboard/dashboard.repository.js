const { connectDatabase } = require("../../../config/database");

class DashboardRepository {
  async getDashboardData() {
    const pool = await connectDatabase();

    const result = await pool.request().query(`
      SELECT
        (SELECT COUNT(*) FROM dbo.Users) AS TotalUsers,
        (SELECT COUNT(*) FROM dbo.Users WHERE Role = 'Student') AS TotalStudents,
        (SELECT COUNT(*) FROM dbo.Users WHERE Role = 'Instructor') AS TotalInstructors,
        (SELECT COUNT(*) FROM dbo.Users WHERE Role = 'Admin') AS TotalAdmins,
        (SELECT COUNT(*) FROM dbo.Courses) AS TotalCourses,
        (SELECT COUNT(*) FROM dbo.Courses WHERE IsActive = 1) AS ActiveCourses,
        (SELECT COUNT(*) FROM dbo.Quizzes) AS TotalQuizzes,
        (SELECT COUNT(*) FROM dbo.Quizzes WHERE IsPublished = 1) AS PublishedQuizzes,
        (SELECT COUNT(*) FROM dbo.Attempts WHERE IsSubmitted = 1) AS SubmittedAttempts,

        (
          SELECT AVG(
            CAST(A.Score AS FLOAT) /
            NULLIF(Q.TotalPoints, 0) * 100
          )
          FROM dbo.Attempts A
          INNER JOIN (
            SELECT
              QuizId,
              SUM(CAST(Points AS FLOAT)) AS TotalPoints
            FROM dbo.Questions
            GROUP BY QuizId
          ) Q ON Q.QuizId = A.QuizId
          WHERE A.IsSubmitted = 1
            AND Q.TotalPoints > 0
            AND NOT EXISTS (
              SELECT 1
              FROM dbo.AttemptAnswers AA
              INNER JOIN dbo.Questions QQ
                ON QQ.QuestionId = AA.QuestionId
              WHERE AA.AttemptId = A.AttemptId
                AND QQ.QuestionType = 'Essay'
                AND (AA.IsGraded = 0 OR AA.IsGraded IS NULL)
            )
        ) AS AverageSuccessRate;

      SELECT TOP 10
        ActivityId,
        ActorUserId,
        ActorName,
        ActorRole,
        ActivityType,
        Description,
        RelatedEntityType,
        RelatedEntityId,
        CreatedAt
      FROM dbo.AdminActivities
      ORDER BY CreatedAt DESC, ActivityId DESC;
    `);

    return {
      statistics: result.recordsets[0][0],
      recentActivities: result.recordsets[1],
    };
  }
}

module.exports = DashboardRepository;
