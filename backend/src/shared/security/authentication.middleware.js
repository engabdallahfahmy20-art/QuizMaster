function createAuthenticationMiddleware(jwtService, accountStatusRepository) {
  return async function authenticateToken(req, res, next) {
    const authorization = req.headers.authorization;

    if (!authorization || !authorization.startsWith("Bearer ")) {
      return res.status(401).json({
        success: false,
        message: "Authentication token is required",
      });
    }

    const token = authorization.slice(7).trim();

    if (!token) {
      return res.status(401).json({
        success: false,
        message: "Authentication token is required",
      });
    }

    let decoded;

    try {
      decoded = jwtService.verifyToken(token);
    } catch (error) {
      return res.status(401).json({
        success: false,
        message:
          error.name === "TokenExpiredError"
            ? "Token has expired"
            : "Invalid authentication token",
      });
    }

    if (!Number.isSafeInteger(decoded.userId) || decoded.userId <= 0) {
      return res.status(401).json({
        success: false,
        message: "Invalid authentication token",
      });
    }

    try {
      const account = await accountStatusRepository.findById(decoded.userId);

      if (!account || !account.isActive) {
        return res.status(401).json({
          success: false,
          message: "Account is disabled or no longer exists",
        });
      }

      req.user = {
        userId: account.id,
        role: account.role,
        isApproved: Boolean(account.isApproved),
      };

      return next();
    } catch (error) {
      return next(error);
    }
  };
}

function authorizeRole(...allowedRoles) {
  return (req, res, next) => {
    if (!req.user || !allowedRoles.includes(req.user.role)) {
      return res.status(403).json({
        success: false,
        message: "You do not have permission to access this resource",
      });
    }

    return next();
  };
}

function authorizeApprovedInstructor(req, res, next) {
  if (!req.user || req.user.role !== "Instructor") {
    return res.status(403).json({
      success: false,
      message: "Only instructors can access this resource",
    });
  }

  if (!req.user.isApproved) {
    return res.status(403).json({
      success: false,
      message: "Your instructor account is awaiting approval",
    });
  }

  return next();
}

module.exports = {
  createAuthenticationMiddleware,
  authorizeRole,
  authorizeApprovedInstructor,
};
