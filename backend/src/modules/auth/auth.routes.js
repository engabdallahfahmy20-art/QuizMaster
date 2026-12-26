const express = require("express");

const { authController } = require("./auth.module");

const {
  validateRegister,
  validateLogin,
  validateRefreshToken,
  validateLogout,
} = require("./auth.validation");
const loginRateLimiter = require("../../middlewares/login-rate-limit.middleware");

const router = express.Router();

/**
 * @swagger
 * tags:
 *   name: Authentication
 *   description: Student registration and authentication
 */

/**
 * @swagger
 * /auth/register:
 *   post:
 *     summary: Register a new student account
 *     tags: [Authentication]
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
 *               - age
 *               - academicYear
 *               - college
 *               - department
 *               - specialization
 *               - phoneNumber
 *             properties:
 *               fullName:
 *                 type: string
 *                 maxLength: 100
 *                 example: Mohamed Ahmed
 *               email:
 *                 type: string
 *                 maxLength: 255
 *                 format: email
 *                 example: student@example.com
 *               password:
 *                 type: string
 *                 minLength: 8
 *                 example: Password123
 *               age:
 *                 type: integer
 *                 minimum: 10
 *                 maximum: 100
 *                 example: 21
 *               academicYear:
 *                 type: string
 *                 maxLength: 50
 *                 example: Third Year
 *               college:
 *                 type: string
 *                 maxLength: 150
 *                 example: Engineering
 *               department:
 *                 type: string
 *                 maxLength: 150
 *                 example: Computer Science
 *               specialization:
 *                 type: string
 *                 maxLength: 150
 *                 example: Software Engineering
 *               phoneNumber:
 *                 type: string
 *                 maxLength: 30
 *                 example: "01012345678"
 *     responses:
 *       201:
 *         description: Student account created successfully
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: Student account created successfully
 *                 user:
 *                   type: object
 *                   properties:
 *                     UserId:
 *                       type: integer
 *                       example: 15
 *                     FullName:
 *                       type: string
 *                       example: Mohamed Ahmed
 *                     Email:
 *                       type: string
 *                       example: student@example.com
 *                     Role:
 *                       type: string
 *                       example: Student
 *       400:
 *         description: Validation errors
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 success:
 *                   type: boolean
 *                   example: false
 *                 errors:
 *                   type: array
 *                   items:
 *                     type: string
 *                   example:
 *                     - Email is required
 *                     - Password must be at least 8 characters
 *       409:
 *         description: Email is already registered
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: Email is already registered
 */

/**
 * @swagger
 * /auth/login:
 *   post:
 *     summary: Login to an existing account
 *     tags: [Authentication]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - email
 *               - password
 *             properties:
 *               email:
 *                 type: string
 *                 format: email
 *                 example: student@example.com
 *               password:
 *                 type: string
 *                 example: Password123
 *     responses:
 *       200:
 *         description: Login successful
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: Login successful
 *                 token:
 *                   type: string
 *                   example: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
 *                 user:
 *                   type: object
 *                   properties:
 *                     userId:
 *                       type: integer
 *                       example: 15
 *                     fullName:
 *                       type: string
 *                       example: Mohamed Ahmed
 *                     email:
 *                       type: string
 *                       example: student@example.com
 *                     role:
 *                       type: string
 *                       example: Student
 *                     isApproved:
 *                       type: boolean
 *                       example: false
 *       400:
 *         description: Validation errors
 *       401:
 *         description: Invalid email or password
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: Invalid email or password
 *       403:
 *         description: Account is disabled
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: Your account is disabled
 */

router.post(
  "/register",
  (req, res, next) => {
    const errors = validateRegister(req.body);

    if (errors.length > 0) {
      return res.status(400).json({
        success: false,
        errors,
      });
    }

    next();
  },
  authController.register,
);

router.post(
  "/login",
  loginRateLimiter,
  (req, res, next) => {
    const errors = validateLogin(req.body);

    if (errors.length > 0) {
      return res.status(400).json({
        success: false,
        errors,
      });
    }

    next();
  },
  authController.login,
);


router.post(
  "/refresh",
  (req, res, next) => {
    const errors = validateRefreshToken(req.body);

    if (errors.length > 0) {
      return res.status(400).json({
        success: false,
        errors,
      });
    }

    next();
  },
  authController.refresh,
);

router.post(
  "/logout",
  (req, res, next) => {
    const errors = validateLogout(req.body);

    if (errors.length > 0) {
      return res.status(400).json({
        success: false,
        errors,
      });
    }

    next();
  },
  authController.logout,
);


module.exports = router;
