class StudentResultsController {
  constructor(service) {
    this.service = service;
    this.countQuizzesTaken = this.countQuizzesTaken.bind(this);
  }

  getMyResults = async (req, res, next) => {
    try {
      const results = await this.service.getStudentResults(req.user.userId);

      return res.status(200).json({
        results,
      });
    } catch (error) {
      return next(error);
    }
  };

  async countQuizzesTaken(req, res) {
    try {
      const result = await this.attemptsService.countQuizzesTaken(
        req.user.userId,
      );

      return this.respond(res, result);
    } catch (error) {
      console.error("Count quizzes taken error:", error.message);

      return res.status(500).json({
        message: "Failed to get student quizzes taken",
      });
    }
  }
}

module.exports = StudentResultsController;
