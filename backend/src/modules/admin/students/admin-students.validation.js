function validateStudentId(req, res, next) {
  const studentId = Number(req.params.studentId);

  if (!Number.isSafeInteger(studentId) || studentId <= 0) {
    return res.status(400).json({
      message: "Invalid student ID",
    });
  }

  req.validatedStudentId = studentId;
  next();
}

function validateStudentStatus(req, res, next) {
  const { isActive } = req.body || {};

  if (typeof isActive !== "boolean") {
    return res.status(400).json({
      message: "isActive must be a boolean",
    });
  }

  req.validatedIsActive = isActive;
  next();
}

module.exports = {
  validateStudentId,
  validateStudentStatus,
};
