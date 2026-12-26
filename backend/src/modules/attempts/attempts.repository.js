const { sql, connectDatabase } = require("../../config/database");

class AttemptsRepository {
  async getPool() {
    return connectDatabase();
  }

  async insertActivity(
    transaction,
    userId,
    activityType,
    description,
    entityType,
    entityId,
  ) {
    await new sql.Request(transaction)
      .input("UserId", sql.Int, userId)
      .input("ActivityType", sql.NVarChar(50), activityType)
      .input("Description", sql.NVarChar(500), description)
      .input("EntityType", sql.NVarChar(50), entityType)
      .input("EntityId", sql.Int, entityId).query(`
        INSERT INTO AdminActivities (
          ActorUserId, ActorName, ActorRole,
          ActivityType, Description,
          RelatedEntityType, RelatedEntityId
        )
        SELECT
          UserId, FullName, Role,
          @ActivityType, @Description,
          @EntityType, @EntityId
        FROM Users
        WHERE UserId = @UserId
      `);
  }

  async rollback(transaction) {
    try {
      if (transaction) {
        await transaction.rollback();
      }
    } catch (error) {
      console.error("Transaction rollback error:", error.message);
    }
  }
}

module.exports = AttemptsRepository;
