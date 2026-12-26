class AdminStudentsController {
  constructor(service) {
    this.service = service;
    this.getAll = this.getAll.bind(this);
    this.updateStatus = this.updateStatus.bind(this);
  }
  async getAll(req, res, next) {
    try {
      const search =
        typeof req.query.search === "string" ? req.query.search.trim() : "";
      const students = await this.service.getAllStudents(search);
      return res.status(200).json({
        students,
        count: students.length,
      });
    } catch (error) {
      return next(error);
    }
  }
  async updateStatus(req, res, next) {
    try {
      const student = await this.service.updateStudentStatus(
        req.validatedStudentId,
        req.validatedIsActive,
        req.user.userId,
      );
      if (!student) {
        return res.status(404).json({
          message: "Student not found",
        });
      }
      return res.status(200).json({
        message: "Student status updated successfully",
        student,
      });
    } catch (error) {
      return next(error);
    }
  }
}
module.exports = AdminStudentsController;
