const {
  validateCreateQuiz,
  validatePositiveId,
} = require("./quizzes.validation");

class QuizzesController {
  constructor(quizzesService) {
    this.quizzesService = quizzesService;

    this.getAll = this.getAll.bind(this);
    this.create = this.create.bind(this);
    this.getByCourse = this.getByCourse.bind(this);
    this.publish = this.publish.bind(this);
    this.getById = this.getById.bind(this);
    this.delete = this.delete.bind(this);
  }

  sendError(res, error, fallbackMessage) {
    const statusCode = error.statusCode || 500;

    if (statusCode === 500) {
      console.error(fallbackMessage, error.message);
    }

    return res.status(statusCode).json({
      message: statusCode === 500 ? fallbackMessage : error.message,
    });
  }

  async getAll(req, res) {
    try {
      const quizzes = await this.quizzesService.getAll(req.user);

      return res.status(200).json({ quizzes });
    } catch (error) {
      return this.sendError(res, error, "Failed to get quizzes");
    }
  }

  async create(req, res) {
    const errors = validateCreateQuiz(req.body);

    if (errors.length > 0) {
      return res.status(400).json({
        message: "Invalid quiz information",
        errors,
      });
    }

    try {
      const quiz = await this.quizzesService.create(req.body, req.user);

      return res.status(201).json({
        message: "Quiz created successfully",
        quizId: quiz.QuizId,
      });
    } catch (error) {
      return this.sendError(res, error, "Failed to create quiz");
    }
  }

  async getByCourse(req, res) {
    const validation = validatePositiveId(req.params.courseId, "course ID");

    if (!validation.isValid) {
      return res.status(400).json({ message: validation.message });
    }

    try {
      const quizzes = await this.quizzesService.getByCourse(
        validation.id,
        req.user,
      );

      return res.status(200).json({ quizzes });
    } catch (error) {
      return this.sendError(res, error, "Failed to get course quizzes");
    }
  }

  async publish(req, res) {
    const validation = validatePositiveId(req.params.quizId, "quiz ID");

    if (!validation.isValid) {
      return res.status(400).json({ message: validation.message });
    }

    try {
      await this.quizzesService.publish(validation.id, req.user);

      return res.status(200).json({
        message: "Quiz published successfully",
      });
    } catch (error) {
      return this.sendError(res, error, "Failed to publish quiz");
    }
  }

  async getById(req, res) {
    const validation = validatePositiveId(req.params.quizId, "quiz ID");

    if (!validation.isValid) {
      return res.status(400).json({ message: validation.message });
    }

    try {
      const quiz = await this.quizzesService.getById(validation.id, req.user);

      if (!quiz) {
        return res.status(404).json({
          message: "Quiz not found or access denied",
        });
      }

      return res.status(200).json({ quiz });
    } catch (error) {
      return this.sendError(res, error, "Failed to get quiz");
    }
  }

  async delete(req, res) {
    const validation = validatePositiveId(req.params.quizId, "quiz ID");

    if (!validation.isValid) {
      return res.status(400).json({
        message: validation.message,
      });
    }

    try {
      await this.quizzesService.delete(validation.id, req.user);

      return res.status(200).json({
        message: "Quiz deleted successfully",
      });
    } catch (error) {
      return this.sendError(res, error, "Failed to delete quiz");
    }
  }

}

module.exports = QuizzesController;
