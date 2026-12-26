const test = require("node:test");
const assert = require("node:assert/strict");

const { validateRegister } = require("./auth.validation");

function validRegistration(overrides = {}) {
  return {
    fullName: "Test Student",
    email: "student@example.com",
    password: "Password123",
    age: 21,
    academicYear: "Third Year",
    college: "Engineering",
    department: "Computer Science",
    specialization: "Software Engineering",
    phoneNumber: "01012345678",
    ...overrides,
  };
}

test("accepts minimum age 10", () => {
  assert.deepEqual(validateRegister(validRegistration({ age: 10 })), []);
});

test("accepts maximum age 100", () => {
  assert.deepEqual(validateRegister(validRegistration({ age: 100 })), []);
});

test("rejects age below 10", () => {
  assert.ok(
    validateRegister(validRegistration({ age: 9 })).some((error) =>
      error.includes("Age"),
    ),
  );
});

test("rejects age above 100", () => {
  assert.ok(
    validateRegister(validRegistration({ age: 101 })).some((error) =>
      error.includes("Age"),
    ),
  );
});

test("rejects decimal age", () => {
  assert.ok(
    validateRegister(validRegistration({ age: 21.5 })).some((error) =>
      error.includes("Age"),
    ),
  );
});

test("accepts academic year of 50 characters", () => {
  assert.deepEqual(
    validateRegister(
      validRegistration({
        academicYear: "A".repeat(50),
      }),
    ),
    [],
  );
});

test("rejects academic year over 50 characters", () => {
  assert.ok(
    validateRegister(
      validRegistration({
        academicYear: "A".repeat(51),
      }),
    ).some((error) => error.includes("Academic year")),
  );
});
