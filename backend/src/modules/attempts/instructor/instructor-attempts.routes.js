const express = require("express");

const controller = require("./instructor-attempts.module");

const {
  authenticateToken,
  authorizeApprovedInstructor,
} = require("../../../shared/security/security.module");

const router = express.Router();

/**
 * @swagger
 * tags:
 *   name: Attempts - Instructor
 *   description: Instructor essay grading and attempt reports
 */

/**
 * @swagger
 * /attempts/instructor/pending-essays:
 *   get:
 *     summary: Get pending essay submissions
 *     tags: [Attempts - Instructor]
 *     security:
 *       - BearerAuth: []
 *     responses:
 *       200:
 *         description: Pending essay submissions retrieved successfully
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Instructor is not approved or access denied
 */
router.get(
  "/instructor/pending-essays",
  authenticateToken,
  authorizeApprovedInstructor,
  controller.getPendingEssays,
);

/**
 * @swagger
 * /attempts/instructor/quiz/{quizId}/essay-submissions:
 *   get:
 *     summary: Get essay submissions for a quiz
 *     tags: [Attempts - Instructor]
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
 *         description: Essay submissions retrieved successfully
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Instructor is not approved or access denied
 *       404:
 *         description: Quiz not found
 */
router.get(
  "/instructor/quiz/:quizId/essay-submissions",
  authenticateToken,
  authorizeApprovedInstructor,
  controller.getEssaySubmissions,
);

/**
 * @swagger
 * /attempts/instructor/attempts/{attemptId}/essay-answers:
 *   get:
 *     summary: Get essay answers for an attempt
 *     tags: [Attempts - Instructor]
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
 *         description: Essay answers retrieved successfully
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Instructor is not approved or access denied
 *       404:
 *         description: Attempt not found
 */
router.get(
  "/instructor/attempts/:attemptId/essay-answers",
  authenticateToken,
  authorizeApprovedInstructor,
  controller.getEssayAnswers,
);

/**
 * @swagger
 * /attempts/instructor/attempts/{attemptId}/questions/{questionId}/grade:
 *   post:
 *     summary: Grade an essay question
 *     tags: [Attempts - Instructor]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: attemptId
 *         required: true
 *         schema:
 *           type: integer
 *         description: Attempt ID
 *       - in: path
 *         name: questionId
 *         required: true
 *         schema:
 *           type: integer
 *         description: Question ID
 *     responses:
 *       200:
 *         description: Essay graded successfully
 *       400:
 *         description: Invalid grading data
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Instructor is not approved or access denied
 *       404:
 *         description: Attempt or question not found
 */
router.post(
  "/instructor/attempts/:attemptId/questions/:questionId/grade",
  authenticateToken,
  authorizeApprovedInstructor,
  controller.gradeEssay,
);

/**
 * @swagger
 * /attempts/instructor/my-results:
 *   get:
 *     summary: Get the current instructor's results
 *     tags: [Attempts - Instructor]
 *     security:
 *       - BearerAuth: []
 *     responses:
 *       200:
 *         description: Instructor results retrieved successfully
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Instructor is not approved or access denied
 */
router.get(
  "/instructor/my-results",
  authenticateToken,
  authorizeApprovedInstructor,
  controller.getMyResults,
);

/**
 * @swagger
 * /attempts/instructor/course/{courseId}/progress:
 *   get:
 *     summary: Get student progress in a course
 *     tags: [Attempts - Instructor]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: courseId
 *         required: true
 *         schema:
 *           type: integer
 *         description: Course ID
 *     responses:
 *       200:
 *         description: Course progress retrieved successfully
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Instructor is not approved or access denied
 *       404:
 *         description: Course not found
 */
router.get(
  "/instructor/course/:courseId/progress",
  authenticateToken,
  authorizeApprovedInstructor,
  controller.getCourseProgress,
);

module.exports = router;
