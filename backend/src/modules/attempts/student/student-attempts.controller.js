const {
  isValidId,
  validateStartAttempt,
  validateAnswer,
  validateSubmit,
  validateViolation,
} = require("../attempts.validation");

class StudentAttemptsController {
  constructor(attemptsService) {
    this.attemptsService = attemptsService;

    this.start = this.start.bind(this);
    this.saveAnswer = this.saveAnswer.bind(this);
    this.submit = this.submit.bind(this);
    this.recordViolation = this.recordViolation.bind(this);
    this.getActiveAttempt = this.getActiveAttempt.bind(this);
    this.countQuizzesTaken = this.countQuizzesTaken.bind(this);
  }

  async start(req, res) {
    try {
      if (!validateStartAttempt(req.body)) {
        return res.status(400).json({
          message: "Invalid quiz ID",
        });
      }

      const result = await this.attemptsService.start(
        req.body.quizId,
        req.user.userId,
      );

      return this.respond(res, result, {
        CREATED: 201,
        CONTINUED: 200,
      });
    } catch (error) {
      console.error("Start attempt error:", error.message);
      return res.status(500).json({
        message: "Failed to start quiz attempt",
      });
    }
  }

  async saveAnswer(req, res) {
    try {
      const attemptId = Number(req.params.attemptId);
      const validation = validateAnswer(req.body);

      if (!isValidId(attemptId) || !validation.valid) {
        return res.status(400).json({
          message: validation.message || "Invalid attempt ID",
        });
      }

      const result = await this.attemptsService.saveAnswer(
        attemptId,
        req.user.userId,
        req.body,
      );

      return this.respond(res, result);
    } catch (error) {
      console.error("Save answer error:", error.message);
      return res.status(500).json({
        message: "Failed to save answer",
      });
    }
  }

  async submit(req, res) {
    try {
      const attemptId = Number(req.params.attemptId);

      if (!isValidId(attemptId) || !validateSubmit(req.body)) {
        return res.status(400).json({
          message: "Invalid attempt ID or answers payload",
        });
      }

      const result = await this.attemptsService.submit(
        attemptId,
        req.user.userId,
        req.body.answers,
      );

      return this.respond(res, result);
    } catch (error) {
      console.error("Submit attempt error:", error.message);
      return res.status(500).json({
        message: "Failed to submit quiz",
      });
    }
  }

  async recordViolation(req, res) {
    try {
      const attemptId = Number(req.params.attemptId);

      if (!isValidId(attemptId) || !validateViolation(req.body)) {
        return res.status(400).json({
          message: "Invalid attempt ID or violation reason",
        });
      }

      const result = await this.attemptsService.recordViolation(
        attemptId,
        req.user.userId,
        req.body.reason,
      );

      return this.respond(res, result);
    } catch (error) {
      console.error("Violation error:", error.message);
      return res.status(500).json({
        message: "Failed to record quiz violation",
      });
    }
  }

  async getActiveAttempt(req, res) {
    try {
      const quizId = Number(req.params.quizId);

      if (!isValidId(quizId)) {
        return res.status(400).json({
          message: "Invalid quiz ID",
        });
      }

      const result = await this.attemptsService.getActiveAttempt(
        quizId,
        req.user.userId,
      );

      return this.respond(res, result);
    } catch (error) {
      console.error("Get active attempt error:", error.message);
      return res.status(500).json({
        message: "Failed to restore active attempt",
      });
    }
  }

  async countQuizzesTaken(req, res) {
    try {
      const result = await this.attemptsService.countQuizzesTaken(
        req.user.userId,
      );

      return this.respond(res, result);
    } catch (error) {
      console.error("Count quizzes taken error:", error.message);
      return res.status(500).json({
        message: "Failed to get student quizzes taken",
      });
    }
  }

  respond(res, result, statusMap = {}) {
    const statuses = {
      SUCCESS: 200,
      CREATED: 201,
      CONTINUED: 200,
      NOT_FOUND: 404,
      FORBIDDEN: 403,
      CONFLICT: 409,
      INVALID: 400,
    };

    const status = statusMap[result.status] || statuses[result.status] || 500;

    if (
      result.status === "SUCCESS" ||
      result.status === "CREATED" ||
      result.status === "CONTINUED"
    ) {
      return res.status(status).json(result.data);
    }

    return res.status(status).json({
      message: result.message,
      ...(result.data || {}),
    });
  }
}

module.exports = StudentAttemptsController;
