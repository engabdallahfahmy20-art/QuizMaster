class AdminCoursesController {
  constructor(service) {
    this.service = service;
    this.getAll = this.getAll.bind(this);
  }

  async getAll(req, res, next) {
    try {
      const courses = await this.service.getAllCourses();

      const legacyCourses = courses.map((course) => ({
        CourseId: course.CourseId,
        CourseName: course.CourseName,
        JoinCode: course.JoinCode,
        CreatedAt: course.CreatedAt,
        InstructorId: course.InstructorId,
        InstructorName: course.InstructorName,
        InstructorEmail: course.InstructorEmail,
        StudentCount: course.StudentsCount,
      }));

      return res.status(200).json({
        courses: legacyCourses,
        count: legacyCourses.length,
      });
    } catch (error) {
      return next(error);
    }
  }
}

module.exports = AdminCoursesController;
