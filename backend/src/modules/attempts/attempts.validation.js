function isValidId(value) {
  return Number.isSafeInteger(value) && value > 0;
}

function validateStartAttempt(data = {}) {
  return isValidId(data.quizId);
}

function validateAnswer(data = {}) {
  if (!isValidId(data.questionId)) {
    return { valid: false, message: "Invalid question ID" };
  }

  if (data.selectedOptionId != null && !isValidId(data.selectedOptionId)) {
    return { valid: false, message: "Invalid selected option ID" };
  }

  if (data.textAnswer != null && typeof data.textAnswer !== "string") {
    return { valid: false, message: "Invalid text answer" };
  }

  return { valid: true };
}

function validateSubmit(data = {}) {
  return Array.isArray(data.answers);
}

function validateViolation(data = {}) {
  return ["APP_BACKGROUND", "APP_CLOSED"].includes(data.reason);
}

function validatePoints(value) {
  return (
    typeof value === "number" &&
    Number.isFinite(value) &&
    value >= 0 &&
    value <= 9999.99 &&
    Math.round(value * 100) === value * 100
  );
}

module.exports = {
  isValidId,
  validateStartAttempt,
  validateAnswer,
  validateSubmit,
  validateViolation,
  validatePoints,
};
