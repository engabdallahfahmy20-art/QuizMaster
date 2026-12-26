class StudentResultsService {
  constructor(repository) {
    this.repository = repository;
  }

  async getStudentResults(studentId) {
    return this.repository.findByStudentId(studentId);
  }
}

module.exports = StudentResultsService;
