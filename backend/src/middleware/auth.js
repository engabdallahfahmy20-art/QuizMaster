const jwt = require("jsonwebtoken");
const { sql, poolPromise } = require("../db");

const JWT_SECRET = process.env.JWT_SECRET;

if (!JWT_SECRET) {
  throw new Error("JWT_SECRET is missing from .env");
}

async function authenticateToken(req, res, next) {
  try {
    const authHeader = req.headers.authorization;
    const token = authHeader && authHeader.split(" ")[1];

    if (!token) {
      return res.status(401).json({
        message: "Access token is required",
      });
    }

    let decoded;

    try {
      decoded = jwt.verify(token, JWT_SECRET);
    } catch (error) {
      return res.status(403).json({
        message: "Invalid or expired token",
      });
    }

    if (!Number.isSafeInteger(decoded.userId)) {
      return res.status(403).json({
        message: "Invalid token payload",
      });
    }

    const pool = await poolPromise;

    const result = await pool.request().input("UserId", sql.Int, decoded.userId)
      .query(`
        SELECT
          U.UserId,
          U.FullName,
          U.Email,
          U.Role,
          U.IsActive,
          ISNULL(IP.IsApproved, 0) AS IsApproved
        FROM Users U
        LEFT JOIN InstructorProfiles IP
          ON U.UserId = IP.UserId
        WHERE U.UserId = @UserId
      `);

    if (result.recordset.length === 0) {
      return res.status(401).json({
        message: "User account no longer exists",
      });
    }

    const user = result.recordset[0];

    if (!user.IsActive) {
      return res.status(403).json({
        message: "Your account is disabled",
      });
    }

    // Always use the current database role, not the old token role.
    req.user = {
      userId: user.UserId,
      fullName: user.FullName,
      email: user.Email,
      role: user.Role,
      isActive: user.IsActive,
      isApproved: user.IsApproved,
    };

    next();
  } catch (error) {
    console.error("Authentication error:", error.message);

    return res.status(500).json({
      message: "Authentication service error",
    });
  }
}

// Role authorization helper
authenticateToken.requireRole = (...allowedRoles) => {
  return (req, res, next) => {
    if (!req.user || !allowedRoles.includes(req.user.role)) {
      return res.status(403).json({
        message: "You do not have permission to access this resource",
      });
    }

    next();
  };
};

// Approved instructor authorization helper
authenticateToken.requireApprovedInstructor = (req, res, next) => {
  if (!req.user || req.user.role !== "Instructor") {
    return res.status(403).json({
      message: "Only instructors can access this resource",
    });
  }

  if (!req.user.isApproved) {
    return res.status(403).json({
      message: "Your instructor account is awaiting approval",
    });
  }

  next();
};

module.exports = authenticateToken;
