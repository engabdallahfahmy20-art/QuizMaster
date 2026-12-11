const sql = require("mssql/msnodesqlv8");

const config = {
  server: "(localdb)\\MSSQLLocalDB",
  database: "QuizMaster",
  driver: "ODBC Driver 17 for SQL Server",
  options: {
    trustedConnection: true,
    trustServerCertificate: true,
  },
};

const poolPromise = new sql.ConnectionPool(config)
  .connect()
  .then((pool) => {
    console.log("Connected to QuizMaster database");
    return pool;
  })
  .catch((error) => {
    console.error("Database connection failed:", error.message);
    throw error;
  });

module.exports = {
  sql,
  poolPromise,
};
