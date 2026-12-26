function validateCreateQuiz(data = {}) {
  const errors = [];

  if (!Number.isSafeInteger(data.courseId) || data.courseId <= 0) {
    errors.push("Valid courseId is required");
  }

  if (
    typeof data.title !== "string" ||
    !data.title.trim() ||
    data.title.trim().length > 150
  ) {
    errors.push("Title is required and must not exceed 150 characters");
  }

  if (
    !Number.isSafeInteger(data.durationMinutes) ||
    data.durationMinutes <= 0
  ) {
    errors.push("durationMinutes must be a positive integer");
  }

  if (
    data.allowMultipleAttempts !== undefined &&
    typeof data.allowMultipleAttempts !== "boolean"
  ) {
    errors.push("allowMultipleAttempts must be a boolean");
  }

  if (
    data.description !== undefined &&
    data.description !== null &&
    (typeof data.description !== "string" || data.description.length > 500)
  ) {
    errors.push("Description must not exceed 500 characters");
  }

  return errors;
}

function validatePositiveId(value, fieldName = "ID") {
  const id = Number(value);

  if (!Number.isSafeInteger(id) || id <= 0) {
    return {
      isValid: false,
      id: null,
      message: `Invalid ${fieldName}`,
    };
  }

  return { isValid: true, id, message: null };
}

module.exports = {
  validateCreateQuiz,
  validatePositiveId,
};
