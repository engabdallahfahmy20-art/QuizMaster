const express = require("express");

const { usersController } = require("./users.module");
const { validateUserId } = require("./users.validation");

const { authenticateToken } = require("../../shared/security/security.module");

const router = express.Router();

/**
 * @swagger
 * tags:
 *   name: Users
 *   description: User information
 */

/**
 * @swagger
 * /users/{id}:
 *   get:
 *     summary: Get user by ID
 *     description: Users can access their own information. Admins can access any user.
 *     tags: [Users]
 *     security:
 *       - BearerAuth: []
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: integer
 *           minimum: 1
 *     responses:
 *       200:
 *         description: User retrieved successfully
 *       400:
 *         description: Invalid user ID
 *       401:
 *         description: Authentication required
 *       403:
 *         description: Access denied
 *       404:
 *         description: User not found
 */
router.get(
  "/:id",
  authenticateToken,
  (req, res, next) => {
    const errors = validateUserId(req.params.id);

    if (errors.length > 0) {
      return res.status(400).json({
        success: false,
        errors,
      });
    }

    const requestedUserId = Number(req.params.id);

    if (req.user.userId !== requestedUserId && req.user.role !== "Admin") {
      return res.status(403).json({
        success: false,
        message: "You do not have permission to access this user",
      });
    }

    next();
  },
  usersController.getById,
);

module.exports = router;
