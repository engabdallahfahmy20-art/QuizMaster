class AdminCoursesRepository {
  constructor(coursesRepository) {
    this.coursesRepository = coursesRepository;
  }

  async findAll() {
    return this.coursesRepository.findAllForAdmin();
  }
}

module.exports = AdminCoursesRepository;
