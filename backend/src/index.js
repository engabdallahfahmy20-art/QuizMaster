const express = require("express");
const cors = require("cors");

require("dotenv").config();

const { poolPromise } = require("./db");

const authRoutes = require("./routes/auth");
const coursesRoutes = require("./routes/courses");
const quizzesRoutes = require("./routes/quizzes");
const questionsRoutes = require("./routes/questions");
const attemptsRoutes = require("./routes/attempts");
const adminRoutes = require("./routes/admin");

const authenticateToken = require("./middleware/auth");

const app = express();

// Middleware
app.use(cors());
app.use(express.json({ limit: "1mb" }));

// Public routes
app.use("/api/auth", authRoutes);

// Protected API routes
app.use("/api/courses", authenticateToken, coursesRoutes);
app.use("/api/quizzes", authenticateToken, quizzesRoutes);
app.use("/api/questions", authenticateToken, questionsRoutes);
app.use("/api/attempts", authenticateToken, attemptsRoutes);
app.use("/api/admin", authenticateToken, adminRoutes);

// API status
app.get("/", (req, res) => {
  return res.status(200).json({
    message: "QuizMaster API is running",
  });
});

// Protected database test
app.get(
  "/db-test",
  authenticateToken,
  authenticateToken.requireRole("Admin"),
  async (req, res) => {
    try {
      const pool = await poolPromise;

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
  },
);

// Handle unknown routes
app.use((req, res) => {
  return res.status(404).json({
    message: "API endpoint not found",
  });
});

// General error handler
app.use((error, req, res, next) => {
  console.error("Unhandled server error:", error.message);

  if (res.headersSent) {
    return next(error);
  }

  return res.status(500).json({
    message: "Internal server error",
  });
});

const PORT = process.env.PORT || 5000;

app.listen(PORT, "0.0.0.0", () => {
  console.log(`Server is running on port ${PORT}`);
  console.log("Accepting connections on all network interfaces");
});
