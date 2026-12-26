class InstructorAttemptsService {
  constructor(repository) {
    this.repository = repository;
  }

  async getPendingEssays(instructorId) {
    return this.repository.findPendingEssays(instructorId);
  }

  async getEssaySubmissions(quizId, instructorId) {
    return this.repository.findEssaySubmissions(quizId, instructorId);
  }

  async getEssayAnswers(attemptId, instructorId) {
    return this.repository.findEssayAnswers(attemptId, instructorId);
  }

  async gradeEssay(attemptId, questionId, instructorId, pointsEarned) {
    return this.repository.gradeEssay(
      attemptId,
      questionId,
      instructorId,
      pointsEarned,
    );
  }

  async getMyResults(instructorId) {
    return this.repository.findMyResults(instructorId);
  }

  async getCourseProgress(courseId, instructorId) {
    return this.repository.findCourseProgress(courseId, instructorId);
  }

  async getMyResults(instructorId) {
    return this.repository.findMyResults(instructorId);
  }

  async getCourseProgress(courseId, instructorId) {
    return this.repository.findCourseProgress(courseId, instructorId);
  }
}

module.exports = InstructorAttemptsService;
