const express = require("express");

const quizzesController = require("./quizzes.module");

const {
  authenticateToken,
  authorizeApprovedInstructor,
} = require("../../shared/security/security.module");

const router = express.Router();

/**
 * @swagger
 * tags:
 *   name: Quizzes
 *   description: Quiz management
 */

/**
 * @swagger
 * /quizzes:
 *   get:
 *     summary: Get quizzes available to the authenticated user
 *     tags: [Quizzes]
 *     security:
 *       - BearerAuth: []
 *     description: Supports Student and approved Instructor roles.
 *     responses:
 *       200:
 *         description: Quizzes retrieved successfully
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Access denied or instructor not approved
 *       500:
 *         description: Failed to get quizzes
 */
router.use(authenticateToken);

router.get("/", quizzesController.getAll);

/**
 * @swagger
 * /quizzes:
 *   post:
 *     summary: Create a quiz
 *     tags: [Quizzes]
 *     security:
 *       - BearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - courseId
 *               - title
 *               - durationMinutes
 *             properties:
 *               courseId:
 *                 type: integer
 *                 example: 1
 *               title:
 *                 type: string
 *                 maxLength: 150
 *                 example: Final Exam
 *               description:
 *                 type: string
 *                 nullable: true
 *                 maxLength: 500
 *                 example: Final course examination
 *               durationMinutes:
 *                 type: integer
 *                 minimum: 1
 *                 example: 60
 *               allowMultipleAttempts:
 *                 type: boolean
 *                 example: false
 *     responses:
 *       201:
 *         description: Quiz created successfully
 *       400:
 *         description: Invalid quiz information
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Instructor not approved or cannot create quiz for this course
 *       500:
 *         description: Failed to create quiz
 */
router.post("/", authorizeApprovedInstructor, quizzesController.create);

/**
 * @swagger
 * /quizzes/course/{courseId}:
 *   get:
 *     summary: Get quizzes by course
 *     tags: [Quizzes]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: courseId
 *         required: true
 *         schema:
 *           type: integer
 *           minimum: 1
 *     responses:
 *       200:
 *         description: Course quizzes retrieved successfully
 *       400:
 *         description: Invalid course ID
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Access denied
 *       500:
 *         description: Failed to get course quizzes
 */
router.get("/course/:courseId", quizzesController.getByCourse);

/**
 * @swagger
 * /quizzes/{quizId}/publish:
 *   patch:
 *     summary: Publish a quiz
 *     tags: [Quizzes]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: quizId
 *         required: true
 *         schema:
 *           type: integer
 *           minimum: 1
 *     responses:
 *       200:
 *         description: Quiz published successfully
 *       400:
 *         description: Invalid quiz ID
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Instructor not approved
 *       404:
 *         description: Quiz not found, already published, or not owned by instructor
 *       500:
 *         description: Failed to publish quiz
 */
router.patch(
  "/:quizId/publish",
  authorizeApprovedInstructor,
  quizzesController.publish,
);

/**
 * @swagger
 * /quizzes/{quizId}:
 *   delete:
 *     summary: Delete an instructor-owned quiz
 *     tags: [Quizzes]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: quizId
 *         required: true
 *         schema:
 *           type: integer
 *           minimum: 1
 *     responses:
 *       200:
 *         description: Quiz deleted successfully
 *       400:
 *         description: Invalid quiz ID
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Instructor not approved
 *       404:
 *         description: Quiz not found or not owned
 *       409:
 *         description: Quiz has student attempts
 */
router.delete(
  "/:quizId",
  authorizeApprovedInstructor,
  quizzesController.delete,
);

/**
 * @swagger
 * /quizzes/{quizId}:
 *   get:
 *     summary: Get quiz details
 *     tags: [Quizzes]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: quizId
 *         required: true
 *         schema:
 *           type: integer
 *           minimum: 1
 *     responses:
 *       200:
 *         description: Quiz retrieved successfully
 *       400:
 *         description: Invalid quiz ID
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Access denied
 *       404:
 *         description: Quiz not found or access denied
 *       500:
 *         description: Failed to get quiz
 */
router.get("/:quizId", quizzesController.getById);

module.exports = router;
