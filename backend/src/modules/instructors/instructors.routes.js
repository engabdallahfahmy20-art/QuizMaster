const express = require("express");

const instructorsController = require("./instructors.module");

const {
  validateCreateInstructor,
  validateInstructorId,
  validateInstructorStatus,
} = require("./instructors.validation");

const {
  authenticateToken,
  authorizeRole,
} = require("../../shared/security/security.module");

const router = express.Router();

router.use(authenticateToken, authorizeRole("Admin"));

/**
 * @swagger
 * /admin/instructors:
 *   get:
 *     summary: Get all instructors
 *     description: Returns all instructor accounts. Admin access required.
 *     tags: [Instructors]
 *     security:
 *       - BearerAuth: []
 *     responses:
 *       200:
 *         description: Instructors retrieved successfully
 *         content:
 *           application/json:
 *             example:
 *               instructors:
 *                 - id: 1
 *                   fullName: Ahmed Mohamed
 *                   email: ahmed@example.com
 *       401:
 *         description: Authentication required
 *       403:
 *         description: Admin access required
 */
router.get("/", instructorsController.getAll);

/**
 * @swagger
 * /admin/instructors:
 *   post:
 *     summary: Create instructor
 *     description: Creates and approves an instructor account. Admin access required.
 *     tags: [Instructors]
 *     security:
 *       - BearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - fullName
 *               - email
 *               - password
 *             properties:
 *               fullName:
 *                 type: string
 *                 maxLength: 100
 *                 example: Ahmed Mohamed
 *               email:
 *                 type: string
 *                 maxLength: 255
 *                 example: ahmed@example.com
 *               password:
 *                 type: string
 *                 minLength: 8
 *                 example: Password123
 *               college:
 *                 type: string
 *                 nullable: true
 *                 maxLength: 150
 *               department:
 *                 type: string
 *                 nullable: true
 *                 maxLength: 150
 *               specialization:
 *                 type: string
 *                 nullable: true
 *                 maxLength: 150
 *               academicDegree:
 *                 type: string
 *                 nullable: true
 *                 maxLength: 100
 *               phoneNumber:
 *                 type: string
 *                 nullable: true
 *                 maxLength: 30
 *     responses:
 *       201:
 *         description: Instructor created successfully
 *         content:
 *           application/json:
 *             example:
 *               message: Instructor account created and approved successfully
 *               instructor:
 *                 id: 2
 *                 fullName: Ahmed Mohamed
 *                 email: ahmed@example.com
 *       400:
 *         description: Validation error
 *       401:
 *         description: Authentication required
 *       403:
 *         description: Admin access required
 *       409:
 *         description: Email is already registered
 */
router.post("/", validateCreateInstructor, instructorsController.create);

/**
 * @swagger
 * /admin/instructors/{instructorId}/status:
 *   patch:
 *     summary: Update instructor status
 *     description: Activates or deactivates an instructor account. Admin access required.
 *     tags: [Instructors]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: instructorId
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
 *               - isActive
 *             properties:
 *               isActive:
 *                 type: boolean
 *                 example: true
 *     responses:
 *       200:
 *         description: Instructor status updated successfully
 *       400:
 *         description: Invalid instructor ID or status
 *       401:
 *         description: Authentication required
 *       403:
 *         description: Admin access required
 *       404:
 *         description: Instructor not found
 */
router.patch(
  "/:instructorId/status",
  validateInstructorId,
  validateInstructorStatus,
  instructorsController.updateStatus,
);

module.exports = router;
