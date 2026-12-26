const express = require("express");

const attemptsController = require("./student/student-attempts.module");
const studentResultsController = require("./student/student-results.module");
const studentQuizStatsController = require("./student/student-quiz-stats/student-quiz-stats.module");

const {
  authenticateToken,
  authorizeRole,
} = require("../../shared/security/security.module");

const router = express.Router();

router.use(authenticateToken);
router.use(authorizeRole("Student"));

/**
 * @swagger
 * tags:
 *   name: Attempts - Student
 *   description: Student quiz attempt operations
 */

/**
 * @swagger
 * /attempts/start:
 *   post:
 *     summary: Start a quiz attempt
 *     tags: [Attempts - Student]
 *     security:
 *       - BearerAuth: []
 *     responses:
 *       200:
 *         description: Quiz attempt started successfully
 *       400:
 *         description: Invalid request or quiz cannot be started
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Student access denied
 */
router.post("/start", attemptsController.start);

/**
 * @swagger
 * /attempts/{attemptId}/answers:
 *   post:
 *     summary: Save an answer in an attempt
 *     tags: [Attempts - Student]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: attemptId
 *         required: true
 *         schema:
 *           type: integer
 *         description: Attempt ID
 *     responses:
 *       200:
 *         description: Answer saved successfully
 *       400:
 *         description: Invalid answer or attempt data
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Access denied
 *       404:
 *         description: Attempt or question not found
 */
router.post("/:attemptId/answers", attemptsController.saveAnswer);

/**
 * @swagger
 * /attempts/{attemptId}/submit:
 *   post:
 *     summary: Submit a quiz attempt
 *     tags: [Attempts - Student]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: attemptId
 *         required: true
 *         schema:
 *           type: integer
 *         description: Attempt ID
 *     responses:
 *       200:
 *         description: Attempt submitted successfully
 *       400:
 *         description: Invalid attempt or submission request
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Access denied
 *       404:
 *         description: Attempt not found
 */
router.post("/:attemptId/submit", attemptsController.submit);

/**
 * @swagger
 * /attempts/{attemptId}/violation:
 *   post:
 *     summary: Record an attempt violation
 *     tags: [Attempts - Student]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: attemptId
 *         required: true
 *         schema:
 *           type: integer
 *         description: Attempt ID
 *     responses:
 *       200:
 *         description: Violation recorded successfully
 *       400:
 *         description: Invalid attempt ID or violation reason
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Access denied
 *       404:
 *         description: Attempt not found
 */
router.post("/:attemptId/violation", attemptsController.recordViolation);

/**
 * @swagger
 * /attempts/student/my-results:
 *   get:
 *     summary: Get the current student's results
 *     tags: [Attempts - Student]
 *     security:
 *       - BearerAuth: []
 *     responses:
 *       200:
 *         description: Student results retrieved successfully
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Student access denied
 */
router.get("/student/my-results", studentResultsController.getMyResults);

/**
 * @swagger
 * /attempts/student/quiz/{quizId}/active-attempt:
 *   get:
 *     summary: Get the active attempt for a quiz
 *     tags: [Attempts - Student]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: quizId
 *         required: true
 *         schema:
 *           type: integer
 *         description: Quiz ID
 *     responses:
 *       200:
 *         description: Active attempt retrieved successfully
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Student access denied
 *       404:
 *         description: No active attempt found
 */
router.get(
  "/student/quiz/:quizId/active-attempt",
  attemptsController.getActiveAttempt,
);

/**
 * @swagger
 * /attempts/student/quizzes-taken:
 *   get:
 *     summary: Get quizzes taken by the current student
 *     tags: [Attempts - Student]
 *     security:
 *       - BearerAuth: []
 *     responses:
 *       200:
 *         description: Quizzes taken retrieved successfully
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Student access denied
 */
router.get(
  "/student/quizzes-taken",
  studentQuizStatsController.getQuizzesTaken,
);

module.exports = router;
