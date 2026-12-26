const readline = require("node:readline/promises");
const { stdin, stdout } = require("node:process");

const FirstAdminRepository = require("./first-admin.repository");
const PasswordHasher = require("../shared/security/passwordHasher");
const { sql } = require("../config/database");

function promptHidden(label) {
  return new Promise((resolve, reject) => {
    if (!stdin.isTTY || typeof stdin.setRawMode !== "function") {
      reject(new Error("Run this script from an interactive terminal."));
      return;
    }

    let value = "";

    stdout.write(label);
    stdin.setRawMode(true);
    stdin.resume();
    stdin.setEncoding("utf8");

    const cleanup = () => {
      stdin.removeListener("data", handleInput);
      stdin.setRawMode(false);
      stdin.pause();
      stdout.write("\n");
    };

    const handleInput = (chunk) => {
      for (const char of chunk) {
        if (char === "\u0003" || char === "\u0004") {
          cleanup();
          reject(new Error("INPUT_CANCELLED"));
          return;
        }

        if (char === "\r" || char === "\n") {
          cleanup();
          resolve(value);
          return;
        }

        if (char === "\u007f" || char === "\b") {
          if (value.length > 0) {
            value = value.slice(0, -1);
            stdout.write("\b \b");
          }
          continue;
        }

        if (char >= " ") {
          value += char;
          stdout.write("*");
        }
      }
    };

    stdin.on("data", handleInput);
  });
}

function validateAdminInput({ fullName, email, password }) {
  if (!fullName || fullName.length > 100) {
    throw new Error("Name is required and must not exceed 100 characters.");
  }

  if (email.length > 255 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    throw new Error("Please enter a valid email address.");
  }

  if (password.length < 8) {
    throw new Error("Password must contain at least 8 characters.");
  }
}

async function main() {
  const terminal = readline.createInterface({
    input: stdin,
    output: stdout,
  });

  let fullName;
  let email;

  try {
    console.log("\n=== QuizMaster First Admin Setup ===\n");

    fullName = (await terminal.question("Full name: ")).trim();
    email = (await terminal.question("Email: ")).trim().toLowerCase();
  } finally {
    terminal.close();
  }

  const password = await promptHidden("Password: ");
  const confirmation = await promptHidden("Confirm password: ");

  if (password !== confirmation) {
    throw new Error("Passwords do not match.");
  }

  validateAdminInput({ fullName, email, password });

  const passwordHasher = new PasswordHasher();
  const passwordHash = await passwordHasher.hash(password);

  const repository = new FirstAdminRepository();

  const admin = await repository.createFirstAdmin({
    fullName,
    email,
    passwordHash,
  });

  console.log("\nFirst administrator created successfully.");
  console.log(`User ID: ${admin.userId}`);
  console.log(`Email: ${admin.email}`);
  console.log(`Role: ${admin.role}`);
}

main()
  .catch((error) => {
    if (error.code === "ADMIN_ALREADY_EXISTS") {
      console.error("\nAn administrator already exists. No changes were made.");
    } else if (error.code === "EMAIL_ALREADY_EXISTS") {
      console.error(
        "\nThis email is already registered. No changes were made.",
      );
    } else {
      console.error("\nAdmin creation failed:", error.message);
    }

    process.exitCode = 1;
  })
  .finally(async () => {
    try {
      await sql.close();
    } catch {
      // Ignore connection cleanup errors.
    }
  });
