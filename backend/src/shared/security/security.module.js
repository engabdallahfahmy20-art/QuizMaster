const JwtService = require("./jwt.service");
const AccountStatusRepository = require("./accountStatus.repository");

const {
  createAuthenticationMiddleware,
  authorizeRole,
  authorizeApprovedInstructor,
} = require("./authentication.middleware");

const jwtService = new JwtService();
const accountStatusRepository = new AccountStatusRepository();

const authenticateToken = createAuthenticationMiddleware(
  jwtService,
  accountStatusRepository,
);

module.exports = {
  authenticateToken,
  authorizeRole,
  authorizeApprovedInstructor,
};
