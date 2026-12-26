const test = require("node:test");
const assert = require("node:assert/strict");

const { validateUserId } = require("./users.validation");

test("accepts a valid positive user ID", () => {
  assert.deepEqual(validateUserId("15"), []);
});

test("rejects zero", () => {
  assert.ok(validateUserId("0").length > 0);
});

test("rejects negative IDs", () => {
  assert.ok(validateUserId("-5").length > 0);
});

test("rejects non-numeric IDs", () => {
  assert.ok(validateUserId("ABC").length > 0);
});

test("rejects decimal IDs", () => {
  assert.ok(validateUserId("1.5").length > 0);
});

test("rejects unsafe integer values", () => {
  assert.ok(validateUserId("999999999999999999999").length > 0);
});
