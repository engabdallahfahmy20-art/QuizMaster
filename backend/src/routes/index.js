const express = require("express");
const router = express.Router();

/**
 * @swagger
 * tags:
 *   name: General
 *   description: General API endpoints
 */

/**
 * @swagger
 * /:
 *   get:
 *     summary: API welcome message
 *     tags: [General]
 *     responses:
 *       200:
 *         description: Welcome message
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 success:
 *                   type: boolean
 *                   example: true
 *                 message:
 *                   type: string
 *                   example: Welcome to QuizMaster API
 */
router.get("/", (req, res) => {
  res.status(200).json({
    success: true,
    message: "Welcome to QuizMaster API",
  });
});

/**
 * @swagger
 * /health:
 *   get:
 *     summary: Check API health
 *     tags: [General]
 *     responses:
 *       200:
 *         description: API is healthy
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 success:
 *                   type: boolean
 *                   example: true
 *                 message:
 *                   type: string
 *                   example: API is healthy
 *                 timestamp:
 *                   type: string
 *                   format: date-time
 */
router.get("/health", (req, res) => {
  res.status(200).json({
    success: true,
    message: "API is healthy",
    timestamp: new Date().toISOString(),
  });
});

const authRoutes = require("../modules/auth/auth.routes");
const usersRoutes = require("../modules/users/users.routes");
const instructorsRoutes = require("../modules/instructors/instructors.routes");
const coursesRoutes = require("../modules/courses/courses.routes");
const quizzesRoutes = require("../modules/quizzes/quizzes.routes");
const questionsRoutes = require("../modules/questions/questions.routes");
const attemptsRoutes = require("../modules/attempts/attempts.routes");
const instructorAttemptsRoutes = require("../modules/attempts/instructor/instructor-attempts.routes");
const adminRoutes = require("../modules/admin/admin.routes");

router.use("/auth", authRoutes);
router.use("/users", usersRoutes);
router.use("/admin/instructors", instructorsRoutes);
router.use("/courses", coursesRoutes);
router.use("/quizzes", quizzesRoutes);
router.use("/questions", questionsRoutes);
router.use("/attempts", instructorAttemptsRoutes);
router.use("/attempts", attemptsRoutes);
router.use("/admin", adminRoutes);

module.exports = router;
