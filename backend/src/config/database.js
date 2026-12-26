const sql = require("mssql/msnodesqlv8");

const config = {
  server: "(localdb)\\MSSQLLocalDB",
  database: "QuizMaster",
  driver: "ODBC Driver 18 for SQL Server",
  options: {
    trustedConnection: true,
    trustServerCertificate: true,
  },
  pool: {
    max: 10,
    min: 0,
    idleTimeoutMillis: 30000,
  },
};

let pool;

async function connectDatabase() {
  if (pool) {
    return pool;
  }

  try {
    pool = await sql.connect(config);

    console.log("SQL Server connected successfully");

    return pool;
  } catch (error) {
    pool = null;
    console.error("Database connection failed:", error.message);
    throw error;
  }
}

module.exports = {
  sql,
  connectDatabase,
};
