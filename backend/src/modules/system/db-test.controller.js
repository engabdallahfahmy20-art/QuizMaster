const { connectDatabase } = require("../../config/database");

class DbTestController {
  constructor(databaseConnector) {
    this.databaseConnector = databaseConnector;
    this.checkConnection = this.checkConnection.bind(this);
  }

  async checkConnection(req, res) {
    try {
      const pool = await this.databaseConnector();
      const result = await pool.request().query(`
        SELECT DB_NAME() AS databaseName
      `);

      return res.status(200).json({
        connected: true,
        database: result.recordset[0].databaseName,
      });
    } catch (error) {
      console.error("Database test error:", error.message);

      return res.status(500).json({
        connected: false,
        message: "Database connection test failed",
      });
    }
  }
}

module.exports = new DbTestController(connectDatabase);
