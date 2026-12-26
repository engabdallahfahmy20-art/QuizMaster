const { sql, connectDatabase } = require("../../../config/database");

class SessionRepository {
  async create({ userId, familyId, refreshTokenHash, expiresAt }) {
    const pool = await connectDatabase();

    const result = await pool
      .request()
      .input("userId", sql.Int, userId)
      .input("familyId", sql.UniqueIdentifier, familyId)
      .input("refreshTokenHash", sql.Char(64), refreshTokenHash)
      .input("expiresAt", sql.DateTime2, expiresAt).query(`
        INSERT INTO dbo.UserSessions (
          UserId,
          FamilyId,
          RefreshTokenHash,
          ExpiresAt
        )
        OUTPUT INSERTED.SessionId AS sessionId
        VALUES (
          @userId,
          @familyId,
          @refreshTokenHash,
          @expiresAt
        )
      `);

    return result.recordset[0];
  }

  async rotate({ oldTokenHash, newTokenHash, newExpiresAt }) {
    const pool = await connectDatabase();
    const transaction = new sql.Transaction(pool);

    await transaction.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);

    try {
      const sessionResult = await new sql.Request(transaction).input(
        "tokenHash",
        sql.Char(64),
        oldTokenHash,
      ).query(`
          SELECT
            S.SessionId AS sessionId,
            S.UserId AS userId,
            S.FamilyId AS familyId,
            S.ExpiresAt AS expiresAt,
            S.RevokedAt AS revokedAt,
            U.Role AS role,
            U.IsActive AS isActive
          FROM dbo.UserSessions S WITH (UPDLOCK, HOLDLOCK)
          INNER JOIN dbo.Users U
            ON U.UserId = S.UserId
          WHERE S.RefreshTokenHash = @tokenHash
        `);

      const session = sessionResult.recordset[0];

      if (!session) {
        await transaction.commit();
        return { status: "INVALID" };
      }

      if (session.revokedAt) {
        await new sql.Request(transaction).input(
          "familyId",
          sql.UniqueIdentifier,
          session.familyId,
        ).query(`
            UPDATE dbo.UserSessions
            SET RevokedAt = SYSUTCDATETIME()
            WHERE FamilyId = @familyId
              AND RevokedAt IS NULL
          `);

        await transaction.commit();
        return { status: "REUSED" };
      }

      if (
        new Date(session.expiresAt).getTime() <= Date.now() ||
        !session.isActive
      ) {
        await new sql.Request(transaction).input(
          "sessionId",
          sql.UniqueIdentifier,
          session.sessionId,
        ).query(`
            UPDATE dbo.UserSessions
            SET RevokedAt = SYSUTCDATETIME()
            WHERE SessionId = @sessionId
              AND RevokedAt IS NULL
          `);

        await transaction.commit();
        return { status: "INVALID" };
      }

      const newSessionResult = await new sql.Request(transaction)
        .input("userId", sql.Int, session.userId)
        .input("familyId", sql.UniqueIdentifier, session.familyId)
        .input("tokenHash", sql.Char(64), newTokenHash)
        .input("expiresAt", sql.DateTime2, newExpiresAt).query(`
          INSERT INTO dbo.UserSessions (
            UserId,
            FamilyId,
            RefreshTokenHash,
            ExpiresAt
          )
          OUTPUT INSERTED.SessionId AS sessionId
          VALUES (
            @userId,
            @familyId,
            @tokenHash,
            @expiresAt
          )
        `);

      const newSessionId = newSessionResult.recordset[0].sessionId;

      await new sql.Request(transaction)
        .input("oldSessionId", sql.UniqueIdentifier, session.sessionId)
        .input("newSessionId", sql.UniqueIdentifier, newSessionId).query(`
          UPDATE dbo.UserSessions
          SET
            RevokedAt = SYSUTCDATETIME(),
            ReplacedBySessionId = @newSessionId
          WHERE SessionId = @oldSessionId
            AND RevokedAt IS NULL
        `);

      await transaction.commit();

      return {
        status: "ROTATED",
        userId: session.userId,
        role: session.role,
      };
    } catch (error) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error(
          "Session rotation rollback failed:",
          rollbackError.message,
        );
      }

      throw error;
    }
  }

  async revoke(refreshTokenHash) {
    const pool = await connectDatabase();

    const result = await pool
      .request()
      .input("tokenHash", sql.Char(64), refreshTokenHash).query(`
        UPDATE dbo.UserSessions
        SET RevokedAt = SYSUTCDATETIME()
        WHERE RefreshTokenHash = @tokenHash
          AND RevokedAt IS NULL
      `);

    return result.rowsAffected[0] > 0;
  }
}

module.exports = SessionRepository;
