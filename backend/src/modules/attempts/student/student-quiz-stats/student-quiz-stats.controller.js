class StudentQuizStatsController {
  constructor(service) {
    this.service = service;
  }

  getQuizzesTaken = async (req, res, next) => {
    try {
      const quizzesTaken = await this.service.getQuizzesTaken(req.user.userId);

      return res.status(200).json({
        quizzesTaken,
      });
    } catch (error) {
      return next(error);
    }
  };
}

module.exports = StudentQuizStatsController;
