class CoursesController {
  constructor(coursesService) {
    this.coursesService = coursesService;
  }

  getInstructorCourses = async (req, res, next) => {
    try {
      const courses = await this.coursesService.getInstructorCourses(
        req.user.userId,
      );

      return res.status(200).json({ courses });
    } catch (error) {
      return next(error);
    }
  };

  createCourse = async (req, res, next) => {
    try {
      const course = await this.coursesService.createCourse(
        req.user.userId,
        req.body,
      );

      return res.status(201).json({
        message: "Course created successfully",
        course,
      });
    } catch (error) {
      if (error.number === 2601 || error.number === 2627) {
        return res.status(409).json({
          message: "Join code is already in use",
        });
      }

      return next(error);
    }
  };

  getAllCoursesForAdmin = async (req, res, next) => {
    try {
      const courses = await this.coursesService.getAllCoursesForAdmin();

      return res.status(200).json({ courses });
    } catch (error) {
      return next(error);
    }
  };

  getAdminCourseDetails = async (req, res, next) => {
    try {
      const courseId = Number(req.params.courseId);

      if (!Number.isSafeInteger(courseId) || courseId <= 0) {
        return res.status(400).json({
          success: false,
          message: "Invalid course ID",
        });
      }

      const result = await this.coursesService.getAdminCourseDetails(courseId);

      if (!result) {
        return res.status(404).json({
          success: false,
          message: "Course not found",
        });
      }

      return res.status(200).json(result);
    } catch (error) {
      return next(error);
    }
  };

  updateCourseStatus = async (req, res, next) => {
    try {
      const courseId = Number(req.params.courseId);

      if (!Number.isSafeInteger(courseId) || courseId <= 0) {
        return res.status(400).json({
          message: "Invalid course ID",
        });
      }

      const isActive = req.params.action === "activate";

      const result = await this.coursesService.updateCourseStatus(
        courseId,
        isActive,
        req.user.userId,
      );

      if (!result) {
        return res.status(404).json({
          message: "Course not found",
        });
      }

      const { course, changed } = result;

      let message;

      if (changed) {
        message = isActive
          ? "Course activated successfully"
          : "Course deactivated successfully";
      } else {
        message = isActive
          ? "Course is already active"
          : "Course is already inactive";
      }

      return res.status(200).json({
        message,
        course,
      });
    } catch (error) {
      return next(error);
    }
  };

  joinCourse = async (req, res, next) => {
    try {
      const result = await this.coursesService.joinCourse(
        req.user.userId,
        req.body.joinCode,
      );

      if (!result) {
        return res.status(404).json({
          message: "Invalid join code or course unavailable",
        });
      }

      return res.status(201).json({
        message: "Joined course successfully",
      });
    } catch (error) {
      if (error.number === 2601 || error.number === 2627) {
        return res.status(409).json({
          message: "You are already enrolled in this course",
        });
      }

      return next(error);
    }
  };

  getStudentCourses = async (req, res, next) => {
    try {
      const courses = await this.coursesService.getStudentCourses(
        req.user.userId,
      );

      return res.status(200).json({ courses });
    } catch (error) {
      return next(error);
    }
  };

  getStudentCourseDetails = async (req, res, next) => {
    try {
      const courseId = Number(req.params.courseId);

      if (!Number.isSafeInteger(courseId) || courseId <= 0) {
        return res.status(400).json({
          message: "Invalid course ID",
        });
      }

      const course = await this.coursesService.getStudentCourseDetails(
        courseId,
        req.user.userId,
      );

      if (!course) {
        return res.status(404).json({
          success: false,
          message: "Course not found or you are not enrolled",
        });
      }

      return res.status(200).json({ course });
    } catch (error) {
      return next(error);
    }
  };

  getAvailableCourses = async (req, res, next) => {
    try {
      const courses = await this.coursesService.getAvailableCourses(
        req.user.role,
      );

      return res.status(200).json({ courses });
    } catch (error) {
      return next(error);
    }
  };
}

module.exports = CoursesController;
