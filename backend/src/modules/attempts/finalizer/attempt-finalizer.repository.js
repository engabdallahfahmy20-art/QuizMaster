const { sql, connectDatabase } = require("../../../config/database");

class AttemptFinalizerRepository {
  async finalizeExpiredAttempts(batchSize = 25) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    let transactionStarted = false;

    try {
      await transaction.begin(sql.ISOLATION_LEVEL.READ_COMMITTED);
      transactionStarted = true;

      const result = await new sql.Request(transaction).input(
        "BatchSize",
        sql.Int,
        batchSize,
      ).query(`
          DECLARE @Expired TABLE (
            AttemptId INT PRIMARY KEY,
            QuizId INT NOT NULL
          );

          INSERT INTO @Expired (AttemptId, QuizId)
          SELECT TOP (@BatchSize)
            A.AttemptId,
            A.QuizId
          FROM Attempts A WITH (
            UPDLOCK,
            READPAST,
            ROWLOCK
          )
          INNER JOIN Quizzes Q
            ON Q.QuizId = A.QuizId
          WHERE
            A.IsSubmitted = 0
            AND GETDATE() >= DATEADD(
              MINUTE,
              1,
              DATEADD(
                MINUTE,
                Q.DurationMinutes,
                A.StartedAt
              )
            )
          ORDER BY
            DATEADD(
              MINUTE,
              Q.DurationMinutes,
              A.StartedAt
            );

          INSERT INTO AttemptAnswers (
            AttemptId,
            QuestionId,
            SelectedOptionId,
            TextAnswer,
            IsCorrect,
            PointsEarned,
            IsGraded,
            AnsweredAt
          )
          SELECT
            EA.AttemptId,
            Q.QuestionId,
            NULL,
            NULL,
            0,
            0,
            1,
            GETDATE()
          FROM @Expired EA
          INNER JOIN Questions Q
            ON Q.QuizId = EA.QuizId
          WHERE NOT EXISTS (
            SELECT 1
            FROM AttemptAnswers AA WITH (UPDLOCK, HOLDLOCK)
            WHERE AA.AttemptId = EA.AttemptId
              AND AA.QuestionId = Q.QuestionId
          );

          UPDATE AA
          SET
            IsCorrect = CASE
              WHEN Q.QuestionType IN ('MCQ', 'TrueFalse')
                AND O.IsCorrect = 1
              THEN 1
              ELSE 0
            END,

            PointsEarned = CASE
              WHEN Q.QuestionType IN ('MCQ', 'TrueFalse')
                AND O.IsCorrect = 1
              THEN Q.Points
              ELSE 0
            END,

            IsGraded = CASE
              WHEN Q.QuestionType = 'Essay'
                AND NULLIF(
                  LTRIM(RTRIM(AA.TextAnswer)),
                  ''
                ) IS NOT NULL
              THEN 0
              ELSE 1
            END,

            GradedAt = CASE
              WHEN Q.QuestionType = 'Essay'
                AND NULLIF(
                  LTRIM(RTRIM(AA.TextAnswer)),
                  ''
                ) IS NOT NULL
              THEN NULL
              ELSE GETDATE()
            END

          FROM AttemptAnswers AA
          INNER JOIN @Expired EA
            ON EA.AttemptId = AA.AttemptId
          INNER JOIN Questions Q
            ON Q.QuestionId = AA.QuestionId
           AND Q.QuizId = EA.QuizId
          LEFT JOIN Options O
            ON O.OptionId = AA.SelectedOptionId
           AND O.QuestionId = AA.QuestionId;

          ;WITH AttemptSummary AS (
            SELECT
              EA.AttemptId,
              ISNULL(SUM(AA.PointsEarned), 0) AS TotalScore,

              SUM(
                CASE
                  WHEN Q.QuestionType = 'Essay'
                    AND AA.IsGraded = 0
                  THEN 1
                  ELSE 0
                END
              ) AS PendingEssays,

              ISNULL(SUM(Q.Points), 0) AS TotalPoints

            FROM @Expired EA
            INNER JOIN Questions Q
              ON Q.QuizId = EA.QuizId
            INNER JOIN AttemptAnswers AA
              ON AA.AttemptId = EA.AttemptId
             AND AA.QuestionId = Q.QuestionId

            GROUP BY EA.AttemptId
          )

          UPDATE A
          SET
            Score = S.TotalScore,
            SubmittedAt = GETDATE(),
            IsSubmitted = 1,

            GradingStatus = CASE
              WHEN S.PendingEssays > 0 THEN 'Pending'
              ELSE 'Graded'
            END

          FROM Attempts A
          INNER JOIN AttemptSummary S
            ON S.AttemptId = A.AttemptId

          WHERE
            A.IsSubmitted = 0
            AND S.TotalPoints > 0;

          SELECT @@ROWCOUNT AS FinalizedCount;
        `);

      await transaction.commit();
      transactionStarted = false;

      return Number(result.recordset[0].FinalizedCount);
    } catch (error) {
      if (transactionStarted) {
        try {
          await transaction.rollback();
        } catch (rollbackError) {
          console.error("Finalizer rollback error:", rollbackError.message);
        }
      }

      throw error;
    }
  }
}

module.exports = AttemptFinalizerRepository;
