const crypto = require("crypto");

const REFRESH_TOKEN_DAYS = 30;

class SessionService {
  constructor(sessionRepository, jwtService) {
    this.sessionRepository = sessionRepository;
    this.jwtService = jwtService;
  }

  createAuthError(message, statusCode) {
    const error = new Error(message);
    error.statusCode = statusCode;
    return error;
  }

  generateRefreshToken() {
    return crypto.randomBytes(32).toString("base64url");
  }

  hashRefreshToken(token) {
    return crypto.createHash("sha256").update(token).digest("hex");
  }

  getRefreshTokenExpiry() {
    const expiresAt = new Date();
    expiresAt.setUTCDate(expiresAt.getUTCDate() + REFRESH_TOKEN_DAYS);

    return expiresAt;
  }

  generateAccessToken(userId, role) {
    return this.jwtService.generateToken({ userId, role });
  }

  async createSession(user) {
    const refreshToken = this.generateRefreshToken();

    await this.sessionRepository.create({
      userId: user.id,
      familyId: crypto.randomUUID(),
      refreshTokenHash: this.hashRefreshToken(refreshToken),
      expiresAt: this.getRefreshTokenExpiry(),
    });

    return {
      token: this.generateAccessToken(user.id, user.role),
      refreshToken,
    };
  }

  async refresh(refreshToken) {
    if (
      typeof refreshToken !== "string" ||
      refreshToken.length < 40 ||
      refreshToken.length > 100
    ) {
      throw this.createAuthError("Invalid refresh token", 401);
    }

    const newRefreshToken = this.generateRefreshToken();

    const result = await this.sessionRepository.rotate({
      oldTokenHash: this.hashRefreshToken(refreshToken),
      newTokenHash: this.hashRefreshToken(newRefreshToken),
      newExpiresAt: this.getRefreshTokenExpiry(),
    });

    if (result.status !== "ROTATED") {
      throw this.createAuthError("Invalid or expired refresh token", 401);
    }

    return {
      token: this.generateAccessToken(result.userId, result.role),
      refreshToken: newRefreshToken,
    };
  }

  async logout(refreshToken) {
    if (
      typeof refreshToken !== "string" ||
      refreshToken.length < 40 ||
      refreshToken.length > 100
    ) {
      return false;
    }

    return this.sessionRepository.revoke(this.hashRefreshToken(refreshToken));
  }
}

module.exports = SessionService;
