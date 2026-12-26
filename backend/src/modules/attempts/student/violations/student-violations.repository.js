const AttemptsRepository = require("../../attempts.repository");
const { sql } = require("../../../../config/database");

class StudentViolationsRepository extends AttemptsRepository {
  async recordViolation(attemptId, studentId, reason) {
    const pool = await this.getPool();
    const transaction = new sql.Transaction(pool);

    try {
      await transaction.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);

      const result = await new sql.Request(transaction)
        .input("AttemptId", sql.Int, attemptId)
        .input("StudentId", sql.Int, studentId).query(`
          SELECT AttemptId
          FROM Attempts WITH (UPDLOCK, HOLDLOCK)
          WHERE AttemptId = @AttemptId
            AND StudentId = @StudentId
            AND IsSubmitted = 0
            AND IsViolation = 0
        `);

      if (!result.recordset.length) {
        await transaction.rollback();

        return {
          status: "NOT_FOUND",
          message: "Active attempt not found",
        };
      }

      await new sql.Request(transaction)
        .input("AttemptId", sql.Int, attemptId)
        .input("Reason", sql.NVarChar(200), reason).query(`
          UPDATE Attempts
          SET
            IsViolation = 1,
            ViolationReason = @Reason,
            ViolatedAt = GETDATE(),
            IsSubmitted = 1,
            SubmittedAt = GETDATE(),
            GradingStatus = 'Graded'
          WHERE AttemptId = @AttemptId
            AND IsSubmitted = 0
            AND IsViolation = 0
        `);

      await transaction.commit();

      return {
        status: "SUCCESS",
        data: {
          message: "Quiz attempt terminated due to violation",
          status: "Violation",
          attemptId,
        },
      };
    } catch (error) {
      await this.rollback(transaction);
      throw error;
    }
  }
}

module.exports = StudentViolationsRepository;
