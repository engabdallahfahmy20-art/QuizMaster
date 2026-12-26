const { isValidId, validatePoints } = require("../attempts.validation");

class InstructorAttemptsController {
  constructor(service) {
    this.service = service;

    this.getPendingEssays = this.getPendingEssays.bind(this);
    this.getEssaySubmissions = this.getEssaySubmissions.bind(this);
    this.getEssayAnswers = this.getEssayAnswers.bind(this);
    this.gradeEssay = this.gradeEssay.bind(this);
    this.getMyResults = this.getMyResults.bind(this);
    this.getCourseProgress = this.getCourseProgress.bind(this);
    this.getMyResults = this.getMyResults.bind(this);
    this.getCourseProgress = this.getCourseProgress.bind(this);
  }

  async getPendingEssays(req, res) {
    try {
      const answers = await this.service.getPendingEssays(req.user.userId);

      return res.status(200).json({ answers });
    } catch (error) {
      console.error("Get pending essays error:", error.message);

      return res.status(500).json({
        message: "Failed to get pending essay answers",
      });
    }
  }

  async getEssaySubmissions(req, res) {
    try {
      const quizId = Number(req.params.quizId);

      if (!isValidId(quizId)) {
        return res.status(400).json({
          message: "Invalid quiz ID",
        });
      }

      const submissions = await this.service.getEssaySubmissions(
        quizId,
        req.user.userId,
      );

      return res.status(200).json({ submissions });
    } catch (error) {
      console.error("Get essay submissions error:", error.message);

      return res.status(500).json({
        message: "Failed to get essay submissions",
      });
    }
  }

  async getEssayAnswers(req, res) {
    try {
      const attemptId = Number(req.params.attemptId);

      if (!isValidId(attemptId)) {
        return res.status(400).json({
          message: "Invalid attempt ID",
        });
      }

      const answers = await this.service.getEssayAnswers(
        attemptId,
        req.user.userId,
      );

      if (!answers.length) {
        return res.status(404).json({
          message: "Essay answers not found",
        });
      }

      return res.status(200).json({ answers });
    } catch (error) {
      console.error("Get essay answers error:", error.message);

      return res.status(500).json({
        message: "Failed to get essay answers",
      });
    }
  }

  async gradeEssay(req, res) {
    try {
      const attemptId = Number(req.params.attemptId);
      const questionId = Number(req.params.questionId);
      const pointsEarned = req.body?.pointsEarned;

      if (
        !isValidId(attemptId) ||
        !isValidId(questionId) ||
        !validatePoints(pointsEarned)
      ) {
        return res.status(400).json({
          message: "Invalid grading data",
        });
      }

      const result = await this.service.gradeEssay(
        attemptId,
        questionId,
        req.user.userId,
        pointsEarned,
      );

      const statusCodes = {
        SUCCESS: 200,
        NOT_FOUND: 404,
        CONFLICT: 409,
        INVALID: 400,
      };

      return res
        .status(statusCodes[result.status] || 500)
        .json(
          result.status === "SUCCESS"
            ? result.data
            : { message: result.message },
        );
    } catch (error) {
      console.error("Grade essay error:", error.message);

      return res.status(500).json({
        message: "Failed to grade essay answer",
      });
    }
  }

  async getMyResults(req, res) {
    try {
      const results = await this.service.getMyResults(req.user.userId);

      return res.status(200).json({
        results,
      });
    } catch (error) {
      console.error("Get instructor results error:", error.message);

      return res.status(500).json({
        message: "Failed to get instructor results",
      });
    }
  }
  async getCourseProgress(req, res) {
    try {
      const courseId = Number(req.params.courseId);

      if (!isValidId(courseId)) {
        return res.status(400).json({
          message: "Invalid course ID",
        });
      }

      const result = await this.service.getCourseProgress(
        courseId,
        req.user.userId,
      );

      if (result.status === "NOT_FOUND") {
        return res.status(404).json({
          message: result.message,
        });
      }

      return res.status(200).json(result.data);
    } catch (error) {
      console.error("Get course progress error:", error.message);

      return res.status(500).json({
        message: "Failed to get course progress",
      });
    }
  }

  async getMyResults(req, res) {
    try {
      const results = await this.service.getMyResults(req.user.userId);

      return res.status(200).json({ results });
    } catch (error) {
      console.error("Get instructor results error:", error.message);

      return res.status(500).json({
        message: "Failed to get instructor results",
      });
    }
  }

  async getCourseProgress(req, res) {
    try {
      const courseId = Number(req.params.courseId);

      if (!isValidId(courseId)) {
        return res.status(400).json({
          message: "Invalid course ID",
        });
      }

      const result = await this.service.getCourseProgress(
        courseId,
        req.user.userId,
      );

      if (!result) {
        return res.status(404).json({
          message: "Course not found",
        });
      }

      return res.status(200).json(result);
    } catch (error) {
      console.error("Get course progress error:", error.message);

      return res.status(500).json({
        message: "Failed to get course progress",
      });
    }
  }
}

module.exports = InstructorAttemptsController;
