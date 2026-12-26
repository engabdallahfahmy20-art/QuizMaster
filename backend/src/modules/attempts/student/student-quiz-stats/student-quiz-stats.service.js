class StudentQuizStatsService {
  constructor(repository) {
    this.repository = repository;
  }

  async getQuizzesTaken(studentId) {
    return this.repository.countQuizzesTaken(studentId);
  }
}

module.exports = StudentQuizStatsService;
