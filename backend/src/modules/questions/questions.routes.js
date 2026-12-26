const express = require("express");

const questionsController = require("./questions.module");

const {
  authenticateToken,
  authorizeRole,
  authorizeApprovedInstructor,
} = require("../../shared/security/security.module");

const router = express.Router();

/**
 * @swagger
 * tags:
 *   name: Questions
 *   description: Quiz questions management
 */

router.use(authenticateToken);

/**
 * @swagger
 * /questions/quiz/{quizId}:
 *   get:
 *     summary: Get student questions without correct answers
 *     tags: [Questions]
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
 *         description: Questions retrieved successfully
 *       400:
 *         description: Invalid quiz ID
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Student access required
 *       404:
 *         description: Quiz not found or access denied
 */
router.get(
  "/quiz/:quizId",
  authorizeRole("Student"),
  questionsController.getStudentQuestions,
);

/**
 * @swagger
 * /questions/instructor/quiz/{quizId}:
 *   get:
 *     summary: Get instructor questions including correct answers
 *     tags: [Questions]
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
 *         description: Questions retrieved successfully
 *       400:
 *         description: Invalid quiz ID
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Approved instructor required
 *       404:
 *         description: Quiz not found or not owned by instructor
 */
router.get(
  "/instructor/quiz/:quizId",
  authorizeApprovedInstructor,
  questionsController.getInstructorQuestions,
);

/**
 * @swagger
 * /questions:
 *   post:
 *     summary: Create a question
 *     tags: [Questions]
 *     security:
 *       - BearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - quizId
 *               - questionText
 *             properties:
 *               quizId:
 *                 type: integer
 *                 example: 1
 *               questionText:
 *                 type: string
 *                 maxLength: 4000
 *                 example: What is object-oriented programming?
 *               questionType:
 *                 type: string
 *                 enum: [MCQ, TrueFalse, Essay]
 *                 default: MCQ
 *               points:
 *                 type: number
 *                 default: 1
 *                 example: 5
 *               options:
 *                 type: array
 *                 minItems: 2
 *                 maxItems: 10
 *                 items:
 *                   type: object
 *                   required:
 *                     - optionText
 *                     - isCorrect
 *                   properties:
 *                     optionText:
 *                       type: string
 *                       maxLength: 500
 *                     isCorrect:
 *                       type: boolean
 *     responses:
 *       201:
 *         description: Question created successfully
 *       400:
 *         description: Invalid question data
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Cannot add questions to this quiz
 */
router.post(
  "/",
  authorizeApprovedInstructor,
  questionsController.createQuestion,
);

/**
 * @swagger
 * /questions/{questionId}:
 *   put:
 *     summary: Update a question
 *     tags: [Questions]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: questionId
 *         required: true
 *         schema:
 *           type: integer
 *           minimum: 1
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - questionText
 *               - points
 *             properties:
 *               questionText:
 *                 type: string
 *                 maxLength: 4000
 *               questionType:
 *                 type: string
 *                 enum: [MCQ, TrueFalse, Essay]
 *                 default: MCQ
 *               points:
 *                 type: number
 *                 example: 5
 *               options:
 *                 type: array
 *                 minItems: 2
 *                 maxItems: 10
 *                 items:
 *                   type: object
 *                   required:
 *                     - optionText
 *                     - isCorrect
 *                   properties:
 *                     optionText:
 *                       type: string
 *                       maxLength: 500
 *                     isCorrect:
 *                       type: boolean
 *     responses:
 *       200:
 *         description: Question updated successfully
 *       400:
 *         description: Invalid question data
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Approved instructor required
 *       404:
 *         description: Question not found or cannot be edited
 *       409:
 *         description: Question already has student answers
 */
router.put(
  "/:questionId",
  authorizeApprovedInstructor,
  questionsController.updateQuestion,
);

/**
 * @swagger
 * /questions/quiz/{quizId}/reorder:
 *   patch:
 *     summary: Reorder quiz questions
 *     tags: [Questions]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: quizId
 *         required: true
 *         schema:
 *           type: integer
 *           minimum: 1
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - questionIds
 *             properties:
 *               questionIds:
 *                 type: array
 *                 items:
 *                   type: integer
 *                   minimum: 1
 *                 uniqueItems: true
 *                 example: [12, 15, 14]
 *     responses:
 *       200:
 *         description: Question order updated successfully
 *       400:
 *         description: Invalid question order or list mismatch
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Cannot reorder questions in this quiz
 */
router.patch(
  "/quiz/:quizId/reorder",
  authorizeApprovedInstructor,
  questionsController.reorderQuestions,
);

/**
 * @swagger
 * /questions/{questionId}:
 *   delete:
 *     summary: Delete a question
 *     tags: [Questions]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: questionId
 *         required: true
 *         schema:
 *           type: integer
 *           minimum: 1
 *     responses:
 *       200:
 *         description: Question deleted successfully
 *       400:
 *         description: Invalid question ID
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Approved instructor required
 *       404:
 *         description: Question not found or cannot be deleted
 *       409:
 *         description: Question already has student answers
 */
router.delete(
  "/:questionId",
  authorizeApprovedInstructor,
  questionsController.deleteQuestion,
);

module.exports = router;
