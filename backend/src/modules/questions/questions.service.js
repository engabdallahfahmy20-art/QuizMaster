class QuestionsService {
  constructor(questionsRepository) {
    this.questionsRepository = questionsRepository;
  }

  async getStudentQuestions(quizId, studentId) {
    const hasAccess = await this.questionsRepository.canStudentAccessQuiz(
      quizId,
      studentId,
    );

    if (!hasAccess) {
      return { status: "NOT_FOUND" };
    }

    const questions =
      await this.questionsRepository.findStudentQuestions(quizId);

    return { status: "SUCCESS", questions };
  }

  async getInstructorQuestions(quizId, instructorId) {
    const questions = await this.questionsRepository.findInstructorQuestions(
      quizId,
      instructorId,
    );

    if (questions === null) {
      return { status: "NOT_FOUND" };
    }

    return { status: "SUCCESS", questions };
  }

  async createQuestion(data, instructorId) {
    return this.questionsRepository.createQuestion(data, instructorId);
  }

  async updateQuestion(questionId, data, instructorId) {
    return this.questionsRepository.updateQuestion(
      questionId,
      data,
      instructorId,
    );
  }

  async reorderQuestions(quizId, questionIds, instructorId) {
    return this.questionsRepository.reorderQuestions(
      quizId,
      questionIds,
      instructorId,
    );
  }

  async deleteQuestion(questionId, instructorId) {
    return this.questionsRepository.deleteQuestion(questionId, instructorId);
  }
}

module.exports = QuestionsService;
