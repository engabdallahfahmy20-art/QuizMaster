class InstructorsController {
  constructor(instructorsService) {
    this.instructorsService = instructorsService;

    this.getAll = this.getAll.bind(this);
    this.create = this.create.bind(this);
    this.updateStatus = this.updateStatus.bind(this);
  }

  async getAll(req, res, next) {
    try {
      const instructors = await this.instructorsService.getAllInstructors();

      return res.status(200).json({
        instructors,
      });
    } catch (error) {
      next(error);
    }
  }

  async create(req, res, next) {
    try {
      const instructor = await this.instructorsService.createInstructor(
        req.body,
        req.user.userId,
      );

      return res.status(201).json({
        message: "Instructor account created and approved successfully",
        instructor,
      });
    } catch (error) {
      next(error);
    }
  }

  async updateStatus(req, res, next) {
    try {
      const instructor = await this.instructorsService.updateInstructorStatus(
        req.instructorId,
        req.body.isActive,
        req.user.userId,
      );

      return res.status(200).json({
        message: req.body.isActive
          ? "Instructor activated successfully"
          : "Instructor deactivated successfully",
        instructor,
      });
    } catch (error) {
      next(error);
    }
  }
}

module.exports = InstructorsController;
