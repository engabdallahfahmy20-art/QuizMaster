function validateCreateCourse(req, res, next) {
  const { courseName, joinCode } = req.body || {};

  if (typeof courseName !== "string" || typeof joinCode !== "string") {
    return res.status(400).json({
      message: "Course name and join code are required",
    });
  }

  const cleanCourseName = courseName.trim();
  const cleanJoinCode = joinCode.trim();

  if (
    !cleanCourseName ||
    cleanCourseName.length > 150 ||
    !cleanJoinCode ||
    cleanJoinCode.length > 20
  ) {
    return res.status(400).json({
      message: "Invalid course name or join code length",
    });
  }

  req.body = {
    courseName: cleanCourseName,
    joinCode: cleanJoinCode,
  };

  return next();
}

module.exports = { validateCreateCourse };
