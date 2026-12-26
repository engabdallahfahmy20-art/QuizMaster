const jwt = require("jsonwebtoken");
const env = require("../../config/env");

class JwtService {
  generateToken(payload) {
    return jwt.sign(
      {
        userId: payload.userId,
        role: payload.role,
      },
      env.jwtSecret,
      {
        expiresIn: env.jwtExpiresIn,
      },
    );
  }

  verifyToken(token) {
    return jwt.verify(token, env.jwtSecret);
  }
}

module.exports = JwtService;
