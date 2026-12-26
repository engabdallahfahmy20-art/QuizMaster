function validateUserId(id) {
  const errors = [];

  if (!/^\d+$/.test(id || "")) {
    errors.push("User ID must be a positive integer");
    return errors;
  }

  const numericId = Number(id);

  if (!Number.isSafeInteger(numericId) || numericId <= 0) {
    errors.push("User ID must be a positive integer");
  }

  return errors;
}

module.exports = {
  validateUserId,
};
