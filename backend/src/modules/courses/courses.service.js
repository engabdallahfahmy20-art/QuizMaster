class CoursesService {
  constructor(coursesRepository) {
    this.coursesRepository = coursesRepository;
  }

  async getInstructorCourses(instructorId) {
    return this.coursesRepository.findByInstructorId(instructorId);
  }

  async createCourse(instructorId, courseData) {
    return this.coursesRepository.create({
      instructorId,
      courseName: courseData.courseName,
      joinCode: courseData.joinCode,
    });
  }

  async getAllCoursesForAdmin() {
    return this.coursesRepository.findAllForAdmin();
  }

  async getAdminCourseDetails(courseId) {
    return this.coursesRepository.findAdminDetailsById(courseId);
  }

  async updateCourseStatus(courseId, isActive, actorUserId) {
    return this.coursesRepository.updateCourseStatus(
      courseId,
      isActive,
      actorUserId,
    );
  }

  async joinCourse(studentId, joinCode) {
    return this.coursesRepository.joinCourse(studentId, joinCode);
  }
  async getStudentCourses(studentId) {
    return this.coursesRepository.findByStudentId(studentId);
  }

  async getStudentCourseDetails(courseId, studentId) {
    return this.coursesRepository.findStudentCourseDetails(courseId, studentId);
  }

  async getAvailableCourses(role) {
    return this.coursesRepository.findAvailableCourses(role);
  }

}



module.exports = CoursesService;
