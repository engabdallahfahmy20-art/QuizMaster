class AdminStudentsService {
  constructor(repository) {
    this.repository = repository;
  }

  async getAllStudents(search = "") {
    return this.repository.findAll(search);
  }

  async updateStudentStatus(studentId, isActive, adminId) {
    return this.repository.updateStatus(studentId, isActive, adminId);
  }
}

module.exports = AdminStudentsService;
