const express = require("express");

const dbTestController = require("./db-test.controller");

const {
  authenticateToken,
  authorizeRole,
} = require("../../shared/security/security.module");

const router = express.Router();

/**
 * @swagger
 * /db-test:
 *   get:
 *     summary: Test database connection
 *     description: Admin-only endpoint to verify the database connection.
 *     tags: [System]
 *     servers:
 *       - url: http://localhost:5000
 *         description: Local Development Server
 *     security:
 *       - BearerAuth: []
 *     responses:
 *       200:
 *         description: Database connection successful
 *         content:
 *           application/json:
 *             example:
 *               connected: true
 *               database: QuizMaster
 *       401:
 *         description: Authentication required
 *       403:
 *         description: Admin access required
 *       500:
 *         description: Database connection failed
 */

router.get(
  "/",
  authenticateToken,
  authorizeRole("Admin"),
  dbTestController.checkConnection,
);

module.exports = router;
