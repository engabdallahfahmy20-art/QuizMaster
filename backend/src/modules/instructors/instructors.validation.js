function validateCreateInstructor(req, res, next) {
  const {
    fullName,
    email,
    password,
    college,
    department,
    specialization,
    academicDegree,
    phoneNumber,
  } = req.body || {};

  const errors = [];

  if (typeof fullName !== "string" || !fullName.trim()) {
    errors.push("Full name is required");
  } else if (fullName.trim().length > 100) {
    errors.push("Full name must not exceed 100 characters");
  }

  if (typeof email !== "string" || !email.trim()) {
    errors.push("Email is required");
  } else if (
    email.trim().length > 255 ||
    !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())
  ) {
    errors.push("Please enter a valid email address");
  }

  if (typeof password !== "string" || password.length < 8) {
    errors.push("Password must be at least 8 characters");
  }

  const optionalFields = [
    { value: college, name: "College", max: 150 },
    { value: department, name: "Department", max: 150 },
    { value: specialization, name: "Specialization", max: 150 },
    { value: academicDegree, name: "Academic degree", max: 100 },
    { value: phoneNumber, name: "Phone number", max: 30 },
  ];

  for (const field of optionalFields) {
    if (field.value != null && typeof field.value !== "string") {
      errors.push(`${field.name} must be text`);
      continue;
    }

    if (
      typeof field.value === "string" &&
      field.value.trim().length > field.max
    ) {
      errors.push(`${field.name} must not exceed ${field.max} characters`);
    }
  }

  if (errors.length) {
    return res.status(400).json({
      success: false,
      errors,
    });
  }

  next();
}

function validateInstructorId(req, res, next) {
  const instructorId = Number(req.params.instructorId);

  if (!Number.isSafeInteger(instructorId) || instructorId <= 0) {
    return res.status(400).json({
      success: false,
      message: "Invalid instructor ID",
    });
  }

  req.instructorId = instructorId;
  next();
}

function validateInstructorStatus(req, res, next) {
  if (typeof req.body?.isActive !== "boolean") {
    return res.status(400).json({
      success: false,
      message: "isActive must be true or false",
    });
  }

  next();
}

module.exports = {
  validateCreateInstructor,
  validateInstructorId,
  validateInstructorStatus,
};
