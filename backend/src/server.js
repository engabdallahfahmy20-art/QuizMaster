const app = require("./app");
const env = require("./config/env");

const { sql, connectDatabase } = require("./config/database");

const attemptFinalizerService = require("./modules/attempts/finalizer/attempt-finalizer.module");

const AttemptFinalizerWorker = require("./workers/attempt-finalizer.worker");

const attemptFinalizerWorker = new AttemptFinalizerWorker(
  attemptFinalizerService,
  {
    batchSize: 25,
    intervalMs: 5000,
  },
);

let server = null;
let isShuttingDown = false;

async function startServer() {
  try {
    await connectDatabase();

    server = app.listen(env.port, "0.0.0.0", () => {
      console.log(`QuizMaster API running on port ${env.port}`);

      console.log(`Environment: ${env.nodeEnv}`);
    });

    attemptFinalizerWorker.start();
  } catch (error) {
    console.error("Server startup failed:", error.message);

    try {
      await sql.close();
    } catch (closeError) {
      console.error("Database shutdown error:", closeError.message);
    }

    process.exitCode = 1;
  }
}

async function shutdown(signal) {
  if (isShuttingDown) {
    return;
  }

  isShuttingDown = true;

  console.log(`${signal} received. Shutting down...`);

  try {
    await attemptFinalizerWorker.stop();

    if (server) {
      await new Promise((resolve, reject) => {
        server.close((error) => {
          if (error) {
            reject(error);
            return;
          }

          resolve();
        });
      });

      console.log("HTTP server closed.");
    }

    await sql.close();

    console.log("Database connection closed.");
    process.exitCode = 0;
  } catch (error) {
    console.error("Shutdown error:", error.message);
    process.exitCode = 1;
  }
}

process.on("SIGINT", () => shutdown("SIGINT"));
process.on("SIGTERM", () => shutdown("SIGTERM"));

startServer();
