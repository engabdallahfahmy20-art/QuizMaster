const express = require("express");
const cors = require("cors");

const env = require("./config/env");
const apiRoutes = require("./routes");

const dbTestRoutes = require("./modules/system/db-test.routes");
const notFoundMiddleware = require("./middlewares/notFound.middleware");
const errorMiddleware = require("./middlewares/error.middleware");

const { swaggerUi, swaggerSpec } = require("./config/swagger");

const app = express();

// Trust only direct client connections.
// Enable proxy trust only when a trusted reverse proxy is configured.
app.set("trust proxy", false);

// Allow browser requests only from explicitly configured origins.
app.use(
  cors({
    origin(origin, callback) {
      if (!origin) {
        return callback(null, true);
      }

      return callback(null, env.corsOrigins.includes(origin));
    },
    optionsSuccessStatus: 204,
  }),
);

app.use(express.json({ limit: "1mb" }));

// API documentation
app.use("/api-docs", swaggerUi.serve, swaggerUi.setup(swaggerSpec));

// API routes
app.use("/api", apiRoutes);

// Protected database test
app.use("/db-test", dbTestRoutes);

// 404 handler
app.use(notFoundMiddleware);

// Global error handler
app.use(errorMiddleware);

module.exports = app;
