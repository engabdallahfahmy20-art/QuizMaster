function validateJoinCourse(req, res, next) {
  const { joinCode } = req.body || {};

  if (
    typeof joinCode !== "string" ||
    !joinCode.trim() ||
    joinCode.trim().length > 20
  ) {
    return res.status(400).json({
      message: "Valid join code is required",
    });
  }

  req.body.joinCode = joinCode.trim();

  return next();
}

module.exports = { validateJoinCourse };
