const AuthRepository = require("./auth.repository");
const AuthService = require("./auth.service");
const AuthController = require("./auth.controller");

const PasswordHasher = require("../../shared/security/passwordHasher");
const JwtService = require("../../shared/security/jwt.service");

const authRepository = new AuthRepository();
const passwordHasher = new PasswordHasher();
const jwtService = new JwtService();

const authService = new AuthService(authRepository, passwordHasher, jwtService);

const authController = new AuthController(authService);

module.exports = {
  authController,
};
