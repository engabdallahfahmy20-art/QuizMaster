const { sql } = require("../../../../config/database");

class StudentAnswersRepository {
  async upsertAnswer(transaction, attemptId, questionId, optionId, textAnswer) {
    await new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("QuestionId", sql.Int, questionId)
      .input("OptionId", sql.Int, optionId)
      .input("TextAnswer", sql.NVarChar(sql.MAX), textAnswer).query(`
        UPDATE AttemptAnswers WITH (UPDLOCK, HOLDLOCK)
        SET
          SelectedOptionId = @OptionId,
          TextAnswer = @TextAnswer,
          IsCorrect = 0,
          PointsEarned = 0,
          IsGraded = 0,
          GradedAt = NULL,
          AnsweredAt = GETDATE()
        WHERE AttemptId = @AttemptId
          AND QuestionId = @QuestionId;

        IF @@ROWCOUNT = 0
        BEGIN
          INSERT INTO AttemptAnswers (
            AttemptId, QuestionId, SelectedOptionId,
            TextAnswer, IsCorrect, PointsEarned,
            IsGraded, AnsweredAt
          )
          VALUES (
            @AttemptId, @QuestionId, @OptionId,
            @TextAnswer, 0, 0, 0, GETDATE()
          );
        END
      `);
  }

  async insertUnansweredAnswers(transaction, attemptId, quizId) {
    await new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("QuizId", sql.Int, quizId).query(`
        INSERT INTO AttemptAnswers (
          AttemptId, QuestionId, SelectedOptionId, TextAnswer,
          IsCorrect, PointsEarned, IsGraded, AnsweredAt
        )
        SELECT
          @AttemptId, Q.QuestionId, NULL, NULL,
          0, 0, 1, GETDATE()
        FROM Questions Q
        WHERE Q.QuizId = @QuizId
          AND NOT EXISTS (
            SELECT 1
            FROM AttemptAnswers AA
            WHERE AA.AttemptId = @AttemptId
              AND AA.QuestionId = Q.QuestionId
          )
      `);
  }

  async gradeAnswers(transaction, attemptId) {
    await new sql.Request(transaction).input("AttemptId", sql.Int, attemptId)
      .query(`
        UPDATE AA
        SET
          IsCorrect = CASE
            WHEN Q.QuestionType IN ('MCQ', 'TrueFalse')
              AND O.IsCorrect = 1 THEN 1 ELSE 0
          END,
          PointsEarned = CASE
            WHEN Q.QuestionType IN ('MCQ', 'TrueFalse')
              AND O.IsCorrect = 1 THEN Q.Points ELSE 0
          END,
          IsGraded = CASE
            WHEN Q.QuestionType = 'Essay'
              AND NULLIF(LTRIM(RTRIM(AA.TextAnswer)), '') IS NOT NULL
            THEN 0 ELSE 1
          END,
          GradedAt = CASE
            WHEN Q.QuestionType = 'Essay'
              AND NULLIF(LTRIM(RTRIM(AA.TextAnswer)), '') IS NOT NULL
            THEN NULL ELSE GETDATE()
          END
        FROM AttemptAnswers AA
        INNER JOIN Questions Q
          ON Q.QuestionId = AA.QuestionId
        LEFT JOIN Options O
          ON O.OptionId = AA.SelectedOptionId
         AND O.QuestionId = AA.QuestionId
        WHERE AA.AttemptId = @AttemptId
      `);
  }

  async getSubmissionSummary(transaction, attemptId, quizId) {
    return new sql.Request(transaction)
      .input("AttemptId", sql.Int, attemptId)
      .input("QuizId", sql.Int, quizId).query(`
        SELECT
          ISNULL(SUM(AA.PointsEarned), 0) AS TotalScore,
          ISNULL(SUM(CASE
            WHEN Q.QuestionType = 'Essay' AND AA.IsGraded = 0
            THEN 1 ELSE 0
          END), 0) AS PendingEssays,
          ISNULL(SUM(Q.Points), 0) AS TotalPoints
        FROM Questions Q
        INNER JOIN AttemptAnswers AA
          ON AA.QuestionId = Q.QuestionId
         AND AA.AttemptId = @AttemptId
        WHERE Q.QuizId = @QuizId
      `);
  }
}

module.exports = StudentAnswersRepository;
