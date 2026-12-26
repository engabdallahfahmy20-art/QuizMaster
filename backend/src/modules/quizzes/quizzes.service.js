class QuizzesService {
  constructor(quizzesRepository) {
    this.quizzesRepository = quizzesRepository;
  }

  ensureSupportedRole(role) {
    if (role !== "Student" && role !== "Instructor") {
      const error = new Error("Access denied");
      error.statusCode = 403;
      throw error;
    }
  }

  ensureApprovedInstructor(user) {
    if (user.role !== "Instructor") {
      const error = new Error("Only instructors can access this resource");
      error.statusCode = 403;
      throw error;
    }

    if (!user.isApproved) {
      const error = new Error("Your instructor account is awaiting approval");
      error.statusCode = 403;
      throw error;
    }
  }

  async getAll(user) {
    this.ensureSupportedRole(user.role);

    if (user.role === "Instructor") {
      this.ensureApprovedInstructor(user);
      return this.quizzesRepository.findAllForInstructor(user.userId);
    }

    return this.quizzesRepository.findAllForStudent(user.userId);
  }

  async getByCourse(courseId, user) {
    this.ensureSupportedRole(user.role);

    if (user.role === "Instructor") {
      this.ensureApprovedInstructor(user);
      return this.quizzesRepository.findByCourseForInstructor(
        courseId,
        user.userId,
      );
    }

    return this.quizzesRepository.findByCourseForStudent(courseId, user.userId);
  }

  async getById(quizId, user) {
    this.ensureSupportedRole(user.role);

    if (user.role === "Instructor") {
      this.ensureApprovedInstructor(user);
      return this.quizzesRepository.findByIdForInstructor(quizId, user.userId);
    }

    return this.quizzesRepository.findByIdForStudent(quizId, user.userId);
  }

  async create(quizData, user) {
    this.ensureApprovedInstructor(user);

    const quiz = await this.quizzesRepository.create(quizData, user.userId);

    if (!quiz) {
      const error = new Error("You cannot create a quiz for this course");
      error.statusCode = 403;
      throw error;
    }

    return quiz;
  }

  async publish(quizId, user) {
    this.ensureApprovedInstructor(user);

    const published = await this.quizzesRepository.publish(quizId, user.userId);

    if (!published) {
      const error = new Error(
        "Quiz not found, already published, or you do not own this quiz",
      );
      error.statusCode = 404;
      throw error;
    }
  }

  async delete(quizId, user) {
    this.ensureApprovedInstructor(user);

    const result = await this.quizzesRepository.delete(quizId, user.userId);

    if (result.status === "NOT_FOUND") {
      const error = new Error("Quiz not found or you do not own this quiz");
      error.statusCode = 404;
      throw error;
    }

    if (result.status === "HAS_ATTEMPTS") {
      const error = new Error("Cannot delete a quiz that has student attempts");
      error.statusCode = 409;
      throw error;
    }
  }
}

module.exports = QuizzesService;
