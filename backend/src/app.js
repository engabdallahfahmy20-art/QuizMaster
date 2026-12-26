const express = require("express");
const cors = require("cors");

const apiRoutes = require("./routes");

const dbTestRoutes = require("./modules/system/db-test.routes");
const notFoundMiddleware = require("./middlewares/notFound.middleware");
const errorMiddleware = require("./middlewares/error.middleware");

const { swaggerUi, swaggerSpec } = require("./config/swagger");

const app = express();

// Restore legacy HTTP middleware behavior.
app.use(cors());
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
