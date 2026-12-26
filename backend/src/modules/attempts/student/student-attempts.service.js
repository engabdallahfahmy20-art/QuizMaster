class StudentAttemptsService {
  constructor(repository) {
    this.repository = repository;
  }

  async start(quizId, studentId) {
    return this.repository.start(quizId, studentId);
  }

  async saveAnswer(attemptId, studentId, answer) {
    return this.repository.saveAnswer(attemptId, studentId, answer);
  }

  async submit(attemptId, studentId, answers) {
    return this.repository.submit(attemptId, studentId, answers);
  }

  async recordViolation(attemptId, studentId, reason) {
    return this.repository.recordViolation(attemptId, studentId, reason);
  }

  async getActiveAttempt(quizId, studentId) {
    return this.repository.findActiveAttempt(quizId, studentId);
  }

  async countQuizzesTaken(studentId) {
    return this.repository.countQuizzesTaken(studentId);
  }
}

module.exports = StudentAttemptsService;
