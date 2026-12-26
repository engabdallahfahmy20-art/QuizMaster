const QUESTION_TYPES = Object.freeze({
  MCQ: "MCQ",
  TRUE_FALSE: "TrueFalse",
  ESSAY: "Essay",
});

function validatePositiveId(value) {
  return Number.isSafeInteger(value) && value > 0;
}

function validateQuestionData(data = {}, isUpdate = false) {
  const {
    questionText,
    questionType = QUESTION_TYPES.MCQ,
    points = isUpdate ? undefined : 1,
    options,
  } = data;

  const questionPoints = Number(points);

  if (
    typeof questionText !== "string" ||
    !questionText.trim() ||
    questionText.trim().length > 4000
  ) {
    return { valid: false, message: "Invalid question text" };
  }

  if (!Object.values(QUESTION_TYPES).includes(questionType)) {
    return { valid: false, message: "Invalid question type" };
  }

  if (
    !Number.isFinite(questionPoints) ||
    questionPoints <= 0 ||
    questionPoints > 9999.99 ||
    Math.round(questionPoints * 100) !== questionPoints * 100
  ) {
    return { valid: false, message: "Invalid question points" };
  }

  if (questionType !== QUESTION_TYPES.ESSAY) {
    if (!Array.isArray(options) || options.length < 2 || options.length > 10) {
      return {
        valid: false,
        message: "Invalid question options",
      };
    }

    const validOptions = options.every(
      (option) =>
        option &&
        typeof option.optionText === "string" &&
        option.optionText.trim().length > 0 &&
        option.optionText.trim().length <= 500 &&
        typeof option.isCorrect === "boolean",
    );

    if (
      !validOptions ||
      options.filter((option) => option.isCorrect).length !== 1
    ) {
      return {
        valid: false,
        message: "Provide one correct answer only",
      };
    }

    if (questionType === QUESTION_TYPES.TRUE_FALSE && options.length !== 2) {
      return {
        valid: false,
        message: "TrueFalse questions must have exactly two options",
      };
    }
  }

  return {
    valid: true,
    type: questionType,
    questionPoints,
  };
}

function validateQuestionOrder(questionIds) {
  return (
    Array.isArray(questionIds) &&
    questionIds.every(validatePositiveId) &&
    new Set(questionIds).size === questionIds.length
  );
}

module.exports = {
  QUESTION_TYPES,
  validatePositiveId,
  validateQuestionData,
  validateQuestionOrder,
};
