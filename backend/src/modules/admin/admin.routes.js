const express = require("express");

const {
  dashboardController,
  activitiesController,
  studentsController,
  coursesController,
} = require("./admin.module");

const {
  authenticateToken,
  authorizeRole,
} = require("../../shared/security/security.module");

const {
  validateStudentId,
  validateStudentStatus,
} = require("./students/admin-students.validation");

const router = express.Router();

router.use(authenticateToken, authorizeRole("Admin"));

/**
 * @swagger
 * /admin/dashboard:
 *   get:
 *     summary: Get admin dashboard
 *     tags: [Admin]
 *     security:
 *       - BearerAuth: []
 *     responses:
 *       200:
 *         description: Dashboard statistics and recent activities
 *         content:
 *           application/json:
 *             example:
 *               stats:
 *                 totalQuizzes: 10
 *                 totalStudents: 50
 *                 averageSuccessRate: 75.5
 *               recentActivities: []
 *               statistics:
 *                 TotalUsers: 60
 *                 TotalStudents: 50
 *                 TotalInstructors: 8
 *                 TotalAdmins: 2
 *                 TotalCourses: 12
 *                 ActiveCourses: 10
 *                 TotalQuizzes: 10
 *                 PublishedQuizzes: 8
 *                 SubmittedAttempts: 100
 *       401:
 *         description: Authentication required
 *       403:
 *         description: Admin access required
 */
router.get("/dashboard", dashboardController.getDashboard);

/**
 * @swagger
 * /admin/activities:
 *   get:
 *     summary: Get admin activities
 *     tags: [Admin]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: query
 *         name: page
 *         schema:
 *           type: integer
 *           minimum: 1
 *           default: 1
 *       - in: query
 *         name: limit
 *         schema:
 *           type: integer
 *           minimum: 1
 *           maximum: 100
 *           default: 20
 *     responses:
 *       200:
 *         description: Activities retrieved successfully
 *         content:
 *           application/json:
 *             example:
 *               activities: []
 *               pagination:
 *                 page: 1
 *                 limit: 20
 *                 totalCount: 0
 *                 totalPages: 0
 *       400:
 *         description: Invalid pagination parameters
 *       401:
 *         description: Authentication required
 *       403:
 *         description: Admin access required
 */
router.get("/activities", activitiesController.getActivities);

/**
 * @swagger
 * /admin/students:
 *   get:
 *     summary: Get all students
 *     tags: [Admin]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: query
 *         name: search
 *         schema:
 *           type: string
 *         description: Optional student search term
 *     responses:
 *       200:
 *         description: Students retrieved successfully
 *         content:
 *           application/json:
 *             example:
 *               students: []
 *               count: 0
 *       401:
 *         description: Authentication required
 *       403:
 *         description: Admin access required
 */
router.get("/students", studentsController.getAll);

/**
 * @swagger
 * /admin/students/{studentId}/status:
 *   patch:
 *     summary: Update student status
 *     tags: [Admin]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: studentId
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
 *         description: Student status updated successfully
 *         content:
 *           application/json:
 *             example:
 *               message: Student status updated successfully
 *               student:
 *                 UserId: 14
 *                 FullName: Mohamed Ahmed
 *                 IsActive: true
 *       400:
 *         description: Invalid student ID or status
 *       401:
 *         description: Authentication required
 *       403:
 *         description: Admin access required
 *       404:
 *         description: Student not found
 */
router.patch(
  "/students/:studentId/status",
  validateStudentId,
  validateStudentStatus,
  studentsController.updateStatus,
);

/**
 * @swagger
 * /admin/courses:
 *   get:
 *     summary: Get all courses
 *     tags: [Admin]
 *     security:
 *       - BearerAuth: []
 *     responses:
 *       200:
 *         description: Courses retrieved successfully
 *         content:
 *           application/json:
 *             example:
 *               courses:
 *                 - CourseId: 6
 *                   CourseName: Architecture Test Course
 *                   JoinCode: ABC123
 *                   CreatedAt: "2026-12-25T10:00:00.000Z"
 *                   InstructorId: 4
 *                   InstructorName: Ahmed Mohamed
 *                   InstructorEmail: ahmed@example.com
 *                   StudentCount: 10
 *               count: 1
 *       401:
 *         description: Authentication required
 *       403:
 *         description: Admin access required
 */
router.get("/courses", coursesController.getAll);

module.exports = router;
