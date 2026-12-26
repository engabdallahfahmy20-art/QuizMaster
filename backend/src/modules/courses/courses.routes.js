const express = require("express");

const coursesController = require("./courses.module");
const { validateJoinCourse } = require("./join-course.validation");

const {
  authenticateToken,
  authorizeApprovedInstructor,
  authorizeRole,
} = require("../../shared/security/security.module");

const { validateCreateCourse } = require("./courses.validation");

const router = express.Router();

/**
 * @swagger
 * tags:
 *   name: Courses
 *   description: Course management and enrollment
 */

/**
 * @swagger
 * /courses/instructor/my-courses:
 *   get:
 *     summary: Get instructor courses
 *     tags: [Courses]
 *     security:
 *       - BearerAuth: []
 *     responses:
 *       200:
 *         description: Instructor courses retrieved
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Instructor not approved
 */
router.get(
  "/instructor/my-courses",
  authenticateToken,
  authorizeApprovedInstructor,
  coursesController.getInstructorCourses,
);

/**
 * @swagger
 * /courses/student/my-courses:
 *   get:
 *     summary: Get student's enrolled courses
 *     tags: [Courses]
 *     security:
 *       - BearerAuth: []
 *     responses:
 *       200:
 *         description: Student courses retrieved
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Student access required
 */
router.get(
  "/student/my-courses",
  authenticateToken,
  authorizeRole("Student"),
  coursesController.getStudentCourses,
);

/**
 * @swagger
 * /courses/join:
 *   post:
 *     summary: Join a course using join code
 *     tags: [Courses]
 *     security:
 *       - BearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - joinCode
 *             properties:
 *               joinCode:
 *                 type: string
 *                 maxLength: 20
 *                 example: ABC123
 *     responses:
 *       201:
 *         description: Joined course successfully
 *       400:
 *         description: Invalid join code
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Student access required
 *       404:
 *         description: Invalid join code or course unavailable
 *       409:
 *         description: Already enrolled
 */
router.post(
  "/join",
  authenticateToken,
  authorizeRole("Student"),
  validateJoinCourse,
  coursesController.joinCourse,
);

/**
 * @swagger
 * /courses/admin/all:
 *   get:
 *     summary: Get all courses for admin
 *     tags: [Courses]
 *     security:
 *       - BearerAuth: []
 *     responses:
 *       200:
 *         description: All courses retrieved
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Admin access required
 */
router.get(
  "/admin/all",
  authenticateToken,
  authorizeRole("Admin"),
  coursesController.getAllCoursesForAdmin,
);

/**
 * @swagger
 * /courses/admin/{courseId}:
 *   get:
 *     summary: Get course details for admin
 *     tags: [Courses]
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
 *         description: Course details and enrolled students
 *       400:
 *         description: Invalid course ID
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Admin access required
 *       404:
 *         description: Course not found
 */
router.get(
  "/admin/:courseId",
  authenticateToken,
  authorizeRole("Admin"),
  coursesController.getAdminCourseDetails,
);

/**
 * @swagger
 * /courses/admin/{courseId}/deactivate:
 *   patch:
 *     summary: Deactivate a course
 *     tags: [Courses]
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
 *         description: Course deactivated or already inactive
 *       400:
 *         description: Invalid course ID
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Admin access required
 *       404:
 *         description: Course not found
 */
router.patch(
  "/admin/:courseId/deactivate",
  authenticateToken,
  authorizeRole("Admin"),
  (req, res, next) => {
    req.params.action = "deactivate";
    return coursesController.updateCourseStatus(req, res, next);
  },
);

/**
 * @swagger
 * /courses/admin/{courseId}/activate:
 *   patch:
 *     summary: Activate a course
 *     tags: [Courses]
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
 *         description: Course activated or already active
 *       400:
 *         description: Invalid course ID
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Admin access required
 *       404:
 *         description: Course not found
 */
router.patch(
  "/admin/:courseId/activate",
  authenticateToken,
  authorizeRole("Admin"),
  (req, res, next) => {
    req.params.action = "activate";
    return coursesController.updateCourseStatus(req, res, next);
  },
);

/**
 * @swagger
 * /courses:
 *   post:
 *     summary: Create a course
 *     tags: [Courses]
 *     security:
 *       - BearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - courseName
 *               - joinCode
 *             properties:
 *               courseName:
 *                 type: string
 *                 maxLength: 150
 *                 example: Mathematics
 *               joinCode:
 *                 type: string
 *                 maxLength: 20
 *                 example: MATH2026
 *     responses:
 *       201:
 *         description: Course created successfully
 *       400:
 *         description: Invalid course data
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Approved instructor required
 *       409:
 *         description: Join code already in use
 */
router.post(
  "/",
  authenticateToken,
  authorizeApprovedInstructor,
  validateCreateCourse,
  coursesController.createCourse,
);

/**
 * @swagger
 * /courses/{courseId}:
 *   get:
 *     summary: Get student course details
 *     tags: [Courses]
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
 *         description: Course details retrieved
 *       400:
 *         description: Invalid course ID
 *       401:
 *         description: Unauthorized
 *       403:
 *         description: Student access required
 *       404:
 *         description: Course not found or student not enrolled
 */
router.get(
  "/:courseId",
  authenticateToken,
  authorizeRole("Student"),
  coursesController.getStudentCourseDetails,
);

/**
 * @swagger
 * /courses:
 *   get:
 *     summary: Get available courses
 *     tags: [Courses]
 *     security:
 *       - BearerAuth: []
 *     description: Returns available courses according to the authenticated user's role.
 *     responses:
 *       200:
 *         description: Available courses retrieved
 *       401:
 *         description: Unauthorized
 */
router.get("/", authenticateToken, coursesController.getAvailableCourses);

module.exports = router;
