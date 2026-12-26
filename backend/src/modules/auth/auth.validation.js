function validateRegister(data = {}) {
  const errors = [];

  const requiredStrings = [
    ["fullName", "Full name"],
    ["email", "Email"],
    ["password", "Password"],
    ["academicYear", "Academic year"],
    ["college", "College"],
    ["department", "Department"],
    ["specialization", "Specialization"],
    ["phoneNumber", "Phone number"],
  ];

  for (const [field, label] of requiredStrings) {
    if (typeof data[field] !== "string" || !data[field].trim()) {
      errors.push(`${label} is required`);
    }
  }

  if (typeof data.fullName === "string") {
    const name = data.fullName.trim();

    if (name.length > 100) {
      errors.push("Full name must be between 1 and 100 characters");
    }
  }

  if (typeof data.email === "string") {
    const email = data.email.trim();

    if (email.length > 255 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      errors.push("Please enter a valid email address");
    }
  }

  if (typeof data.password === "string" && data.password.length < 8) {
    errors.push("Password must be at least 8 characters");
  }

  if (!Number.isSafeInteger(data.age) || data.age <= 0 || data.age > 120) {
    errors.push("Please enter a valid age");
  }

  if (
    typeof data.academicYear === "string" &&
    data.academicYear.trim().length > 100
  ) {
    errors.push("Academic year must not exceed 100 characters");
  }

  const maxLengths = {
    college: 150,
    department: 150,
    specialization: 150,
    phoneNumber: 30,
  };

  for (const [field, maxLength] of Object.entries(maxLengths)) {
    if (
      typeof data[field] === "string" &&
      data[field].trim().length > maxLength
    ) {
      errors.push(`${field} must not exceed ${maxLength} characters`);
    }
  }

  return errors;
}

function validateLogin(data = {}) {
  const errors = [];

  if (typeof data.email !== "string" || !data.email.trim()) {
    errors.push("Email is required");
  }

  if (typeof data.password !== "string" || !data.password) {
    errors.push("Password is required");
  }

  return errors;
}

module.exports = {
  validateRegister,
  validateLogin,
};
