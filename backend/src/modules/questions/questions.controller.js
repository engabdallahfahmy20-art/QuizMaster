const {
  validatePositiveId,
  validateQuestionData,
  validateQuestionOrder,
} = require("./questions.validation");

class QuestionsController {
  constructor(questionsService) {
    this.questionsService = questionsService;

    this.getStudentQuestions = this.getStudentQuestions.bind(this);
    this.getInstructorQuestions = this.getInstructorQuestions.bind(this);
    this.createQuestion = this.createQuestion.bind(this);
    this.updateQuestion = this.updateQuestion.bind(this);
    this.reorderQuestions = this.reorderQuestions.bind(this);
    this.deleteQuestion = this.deleteQuestion.bind(this);
  }

  async getStudentQuestions(req, res) {
    try {
      const quizId = Number(req.params.quizId);

      if (!validatePositiveId(quizId)) {
        return res.status(400).json({ message: "Invalid quiz ID" });
      }

      const result = await this.questionsService.getStudentQuestions(
        quizId,
        req.user.userId,
      );

      if (result.status === "NOT_FOUND") {
        return res.status(404).json({
          message: "Quiz not found or access denied",
        });
      }

      return res.status(200).json({
        questions: result.questions,
      });
    } catch (error) {
      console.error("Get student questions error:", error.message);

      return res.status(500).json({
        message: "Failed to get questions",
      });
    }
  }

  async getInstructorQuestions(req, res) {
    try {
      const quizId = Number(req.params.quizId);

      if (!validatePositiveId(quizId)) {
        return res.status(400).json({ message: "Invalid quiz ID" });
      }

      const result = await this.questionsService.getInstructorQuestions(
        quizId,
        req.user.userId,
      );

      if (result.status === "NOT_FOUND") {
        return res.status(404).json({
          message: "Quiz not found or you do not own this quiz",
        });
      }

      return res.status(200).json({
        questions: result.questions,
      });
    } catch (error) {
      console.error("Get instructor questions error:", error.message);

      return res.status(500).json({
        message: "Failed to get instructor questions",
      });
    }
  }

  async createQuestion(req, res) {
    try {
      const { quizId, questionText, options } = req.body;
      const numericQuizId = Number(quizId);

      if (!validatePositiveId(numericQuizId)) {
        return res.status(400).json({
          message: "Invalid quiz ID",
        });
      }

      const validation = validateQuestionData(req.body);

      if (!validation.valid) {
        return res.status(400).json({
          message: validation.message,
        });
      }

      const result = await this.questionsService.createQuestion(
        {
          quizId: numericQuizId,
          questionText,
          questionType: validation.type,
          points: validation.questionPoints,
          options,
        },
        req.user.userId,
      );

      if (result.status === "NOT_ALLOWED") {
        return res.status(403).json({
          message: "You cannot add questions to this quiz",
        });
      }

      return res.status(201).json({
        message: "Question created successfully",
        questionId: result.questionId,
        questionOrder: result.questionOrder,
        questionType: validation.type,
      });
    } catch (error) {
      console.error("Create question error:", error.message);

      return res.status(500).json({
        message: "Failed to create question",
      });
    }
  }

  async updateQuestion(req, res) {
    try {
      const questionId = Number(req.params.questionId);

      if (!validatePositiveId(questionId)) {
        return res.status(400).json({
          message: "Invalid question ID",
        });
      }

      const validation = validateQuestionData(req.body, true);

      if (!validation.valid) {
        return res.status(400).json({
          message: validation.message,
        });
      }

      const result = await this.questionsService.updateQuestion(
        questionId,
        {
          questionText: req.body.questionText,
          questionType: validation.type,
          points: validation.questionPoints,
          options: req.body.options,
        },
        req.user.userId,
      );

      if (result.status === "NOT_FOUND") {
        return res.status(404).json({
          message: "Question not found or cannot be edited",
        });
      }

      if (result.status === "HAS_ANSWERS") {
        return res.status(409).json({
          message: "Cannot edit a question that has student answers",
        });
      }

      return res.status(200).json({
        message: "Question updated successfully",
        questionId,
      });
    } catch (error) {
      console.error("Update question error:", error.message);

      return res.status(500).json({
        message: "Failed to update question",
      });
    }
  }

  async reorderQuestions(req, res) {
    try {
      const quizId = Number(req.params.quizId);
      const { questionIds } = req.body;

      if (!validatePositiveId(quizId) || !validateQuestionOrder(questionIds)) {
        return res.status(400).json({
          message: "Invalid question order",
        });
      }

      const result = await this.questionsService.reorderQuestions(
        quizId,
        questionIds,
        req.user.userId,
      );

      if (result.status === "NOT_ALLOWED") {
        return res.status(403).json({
          message: "You cannot reorder questions in this quiz",
        });
      }

      if (result.status === "INVALID_LIST") {
        return res.status(400).json({
          message: "The question list does not match this quiz",
        });
      }

      return res.status(200).json({
        message: "Question order updated successfully",
        questionIds,
      });
    } catch (error) {
      console.error("Reorder questions error:", error.message);

      return res.status(500).json({
        message: "Failed to reorder questions",
      });
    }
  }

  async deleteQuestion(req, res) {
    try {
      const questionId = Number(req.params.questionId);

      if (!validatePositiveId(questionId)) {
        return res.status(400).json({
          message: "Invalid question ID",
        });
      }

      const result = await this.questionsService.deleteQuestion(
        questionId,
        req.user.userId,
      );

      if (result.status === "NOT_FOUND") {
        return res.status(404).json({
          message: "Question not found or cannot be deleted",
        });
      }

      if (result.status === "HAS_ANSWERS") {
        return res.status(409).json({
          message: "Cannot delete a question that has student answers",
        });
      }

      return res.status(200).json({
        message: "Question deleted successfully",
      });
    } catch (error) {
      console.error("Delete question error:", error.message);

      return res.status(500).json({
        message: "Failed to delete question",
      });
    }
  }
}

module.exports = QuestionsController;
