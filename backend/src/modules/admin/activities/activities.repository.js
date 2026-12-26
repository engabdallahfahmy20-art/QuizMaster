const { sql, connectDatabase } = require("../../../config/database");

class ActivitiesRepository {
  async findAll({ page, limit }) {
    const pool = await connectDatabase();
    const offset = (page - 1) * limit;

    const result = await pool
      .request()
      .input("Offset", sql.Int, offset)
      .input("Limit", sql.Int, limit).query(`
        SELECT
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
        ORDER BY CreatedAt DESC, ActivityId DESC
        OFFSET @Offset ROWS
        FETCH NEXT @Limit ROWS ONLY;

        SELECT COUNT(*) AS TotalCount
        FROM dbo.AdminActivities;
      `);

    return {
      activities: result.recordsets[0],
      totalCount: result.recordsets[1][0].TotalCount,
    };
  }
}

module.exports = ActivitiesRepository;
