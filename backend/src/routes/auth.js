const express = require("express");
const bcrypt = require("bcryptjs");
const jwt = require("jsonwebtoken");
const { sql, poolPromise } = require("../db");

const router = express.Router();

// =====================================
// Student Registration
// =====================================
router.post("/register", async (req, res) => {
  let transaction;

  try {
    const {
      fullName,
      email,
      password,
      age,
      academicYear,
      college,
      department,
      specialization,
      phoneNumber,
    } = req.body;

    if (
      typeof fullName !== "string" ||
      typeof email !== "string" ||
      typeof password !== "string" ||
      typeof academicYear !== "string" ||
      typeof college !== "string" ||
      typeof department !== "string" ||
      typeof specialization !== "string" ||
      typeof phoneNumber !== "string"
    ) {
      return res.status(400).json({
        message: "All student registration fields are required",
      });
    }

    const cleanName = fullName.trim();
    const cleanEmail = email.trim().toLowerCase();
    const cleanAcademicYear = academicYear.trim();
    const cleanCollege = college.trim();
    const cleanDepartment = department.trim();
    const cleanSpecialization = specialization.trim();
    const cleanPhoneNumber = phoneNumber.trim();

    if (!cleanName || cleanName.length > 100) {
      return res.status(400).json({
        message: "Full name must be between 1 and 100 characters",
      });
    }

    if (
      cleanEmail.length > 255 ||
      !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(cleanEmail)
    ) {
      return res.status(400).json({
        message: "Please enter a valid email address",
      });
    }

    if (password.length < 8) {
      return res.status(400).json({
        message: "Password must be at least 8 characters",
      });
    }

    if (!Number.isSafeInteger(age) || age <= 0 || age > 120) {
      return res.status(400).json({
        message: "Please enter a valid age",
      });
    }

    if (
      !cleanAcademicYear ||
      !cleanCollege ||
      !cleanDepartment ||
      !cleanSpecialization ||
      !cleanPhoneNumber
    ) {
      return res.status(400).json({
        message: "All student profile fields are required",
      });
    }

    if (
      cleanCollege.length > 150 ||
      cleanDepartment.length > 150 ||
      cleanSpecialization.length > 150 ||
      cleanPhoneNumber.length > 30
    ) {
      return res.status(400).json({
        message: "One or more student profile fields are too long",
      });
    }

    const pool = await poolPromise;
    const passwordHash = await bcrypt.hash(password, 10);

    transaction = new sql.Transaction(pool);
    await transaction.begin();

    // Create User
    const userResult = await new sql.Request(transaction)
      .input("FullName", sql.NVarChar(100), cleanName)
      .input("Email", sql.NVarChar(255), cleanEmail)
      .input("PasswordHash", sql.NVarChar(255), passwordHash).query(`
        INSERT INTO Users (
          FullName,
          Email,
          PasswordHash,
          Role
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
          'Student'
        )
      `);

    const user = userResult.recordset[0];

    // Create Student Profile
    await new sql.Request(transaction)
      .input("UserId", sql.Int, user.UserId)
      .input("Age", sql.Int, age)
      .input("AcademicYear", sql.NVarChar(100), cleanAcademicYear)
      .input("College", sql.NVarChar(150), cleanCollege)
      .input("Department", sql.NVarChar(150), cleanDepartment)
      .input("Specialization", sql.NVarChar(150), cleanSpecialization)
      .input("PhoneNumber", sql.NVarChar(30), cleanPhoneNumber).query(`
        INSERT INTO StudentProfiles (
          UserId,
          Age,
          AcademicYear,
          College,
          Department,
          Specialization,
          PhoneNumber
        )
        VALUES (
          @UserId,
          @Age,
          @AcademicYear,
          @College,
          @Department,
          @Specialization,
          @PhoneNumber
        )
      `);

    // Record Student Registration Activity
    await new sql.Request(transaction)
      .input("UserId", sql.Int, user.UserId)
      .input(
        "Description",
        sql.NVarChar(500),
        `New student registered: ${user.FullName}`,
      ).query(`
        INSERT INTO AdminActivities (
          ActorUserId,
          ActorName,
          ActorRole,
          ActivityType,
          Description,
          RelatedEntityType,
          RelatedEntityId,
          CreatedAt
        )
        SELECT
          UserId,
          FullName,
          Role,
          'STUDENT_REGISTERED',
          @Description,
          'Student',
          UserId,
          SYSUTCDATETIME()
        FROM Users
        WHERE UserId = @UserId
      `);

    await transaction.commit();
    transaction = null;

    return res.status(201).json({
      message: "Student account created successfully",
      user,
    });
  } catch (error) {
    if (transaction) {
      try {
        await transaction.rollback();
      } catch (rollbackError) {
        console.error("Registration rollback error:", rollbackError.message);
      }
    }

    if (error.number === 2601 || error.number === 2627) {
      return res.status(409).json({
        message: "Email is already registered",
      });
    }

    console.error("Registration error:", error);

    return res.status(500).json({
      message: "Server error during registration",
    });
  }
});

// =====================================
// Login
// =====================================
router.post("/login", async (req, res) => {
  try {
    const { email, password } = req.body;

    if (
      typeof email !== "string" ||
      typeof password !== "string" ||
      !email.trim() ||
      !password
    ) {
      return res.status(400).json({
        message: "Email and password are required",
      });
    }

    const pool = await poolPromise;

    const result = await pool
      .request()
      .input("Email", sql.NVarChar(255), email.trim().toLowerCase()).query(`
        SELECT
          U.UserId,
          U.FullName,
          U.Email,
          U.PasswordHash,
          U.Role,
          U.IsActive,
          ISNULL(IP.IsApproved, 0) AS IsApproved
        FROM Users U
        LEFT JOIN InstructorProfiles IP
          ON U.UserId = IP.UserId
        WHERE U.Email = @Email
      `);

    if (result.recordset.length === 0) {
      return res.status(401).json({
        message: "Invalid email or password",
      });
    }

    const user = result.recordset[0];

    const passwordMatch = await bcrypt.compare(password, user.PasswordHash);

    if (!passwordMatch) {
      return res.status(401).json({
        message: "Invalid email or password",
      });
    }

    if (!user.IsActive) {
      return res.status(403).json({
        message: "Your account is disabled",
      });
    }

    const token = jwt.sign(
      {
        userId: user.UserId,
        role: user.Role,
      },
      process.env.JWT_SECRET,
      {
        expiresIn: "1d",
      },
    );

    return res.json({
      message: "Login successful",
      token,
      user: {
        userId: user.UserId,
        fullName: user.FullName,
        email: user.Email,
        role: user.Role,
        isApproved: user.IsApproved,
      },
    });
  } catch (error) {
    console.error("Login error:", error.message);

    return res.status(500).json({
      message: "Server error during login",
    });
  }
});

module.exports = router;
