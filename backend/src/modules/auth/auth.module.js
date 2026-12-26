const AuthRepository = require("./auth.repository");
const AuthService = require("./auth.service");
const AuthController = require("./auth.controller");

const PasswordHasher = require("../../shared/security/passwordHasher");
const JwtService = require("../../shared/security/jwt.service");

const SessionRepository = require("./sessions/session.repository");
const SessionService = require("./sessions/session.service");

const authRepository = new AuthRepository();
const passwordHasher = new PasswordHasher();
const jwtService = new JwtService();

const sessionRepository = new SessionRepository();
const sessionService = new SessionService(sessionRepository, jwtService);

const authService = new AuthService(
  authRepository,
  passwordHasher,
  jwtService,
  sessionService,
);

const authController = new AuthController(authService);

module.exports = {
  authController,
};
