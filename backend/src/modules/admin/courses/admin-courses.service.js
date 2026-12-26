class AdminCoursesService {
  constructor(repository) {
    this.repository = repository;
  }

  async getAllCourses() {
    return this.repository.findAll();
  }
}

module.exports = AdminCoursesService;
