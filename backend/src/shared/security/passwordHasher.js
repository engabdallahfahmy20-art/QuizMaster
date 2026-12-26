const bcrypt = require("bcryptjs");

class PasswordHasher {
  async hash(password) {
    return bcrypt.hash(password, 12);
  }

  async compare(password, hashedPassword) {
    return bcrypt.compare(password, hashedPassword);
  }
}

module.exports = PasswordHasher;
