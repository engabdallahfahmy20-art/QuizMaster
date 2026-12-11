const bcrypt = require("bcryptjs");
const readline = require("readline");
const { sql, poolPromise } = require("../db");

const rl = readline.createInterface({
  input: process.stdin,
  output: process.stdout,
});

function ask(question) {
  return new Promise((resolve) => {
    rl.question(question, resolve);
  });
}

async function createFirstAdmin() {
  let transaction;

  try {
    console.log("\n=== QuizMaster First Admin Setup ===\n");

    const fullName = (await ask("Admin full name: ")).trim();
    const email = (await ask("Admin email: ")).trim().toLowerCase();
    const password = await ask("Admin password (minimum 8 characters): ");

    if (!fullName || fullName.length > 100) {
      throw new Error("Name must be between 1 and 100 characters");
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) || email.length > 255) {
      throw new Error("Invalid email address");
    }

    if (password.length < 8) {
      throw new Error("Password must be at least 8 characters");
    }

    const passwordHash = await bcrypt.hash(password, 10);
    const pool = await poolPromise;

    transaction = new sql.Transaction(pool);
    await transaction.begin(sql.ISOLATION_LEVEL.SERIALIZABLE);

    const adminCheck = await new sql.Request(transaction).query(`
      SELECT TOP 1 UserId
      FROM Users WITH (UPDLOCK, HOLDLOCK)
      WHERE Role = 'Admin'
    `);

    if (adminCheck.recordset.length > 0) {
      throw new Error("An Admin account already exists. Setup cancelled.");
    }

    const emailCheck = await new sql.Request(transaction).input(
      "Email",
      sql.NVarChar(255),
      email,
    ).query(`
        SELECT UserId
        FROM Users
        WHERE Email = @Email
      `);

    if (emailCheck.recordset.length > 0) {
      throw new Error("This email is already registered");
    }

    const result = await new sql.Request(transaction)
      .input("FullName", sql.NVarChar(100), fullName)
      .input("Email", sql.NVarChar(255), email)
      .input("PasswordHash", sql.NVarChar(255), passwordHash).query(`
        INSERT INTO Users (
          FullName,
          Email,
          PasswordHash,
          Role,
          IsActive,
          CreatedAt
        )
        OUTPUT
          INSERTED.UserId,
          INSERTED.FullName,
          INSERTED.Email,
          INSERTED.Role
        VALUES (
          @FullName,
          @Email,
          @PasswordHash,
          'Admin',
          1,
          SYSUTCDATETIME()
        )
      `);

    await transaction.commit();
    transaction = null;

    console.log("\nAdmin account created successfully!");
    console.log(result.recordset[0]);
  } catch (error) {
    if (transaction) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Rollback error:", rollbackError.message);
      }
    }

    console.error("\nAdmin setup failed:", error.message);
    process.exitCode = 1;
  } finally {
    rl.close();

    try {
      const pool = await poolPromise;
      await pool.close();
    } catch (error) {
      // Connection may not have been established.
    }
  }
}

createFirstAdmin();
