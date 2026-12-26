class DashboardController {
  constructor(service) {
    this.service = service;
    this.getDashboard = this.getDashboard.bind(this);
  }

  async getDashboard(req, res, next) {
    try {
      const data = await this.service.getDashboard();
      const statistics = data.statistics;

      return res.status(200).json({
        stats: {
          totalQuizzes: statistics.TotalQuizzes || 0,
          totalStudents: statistics.TotalStudents || 0,
          averageSuccessRate:
            statistics.AverageSuccessRate == null
              ? 0
              : Number(statistics.AverageSuccessRate.toFixed(2)),
        },
        recentActivities: data.recentActivities,

        // Additional fields retained from the new backend.
        statistics: {
          TotalUsers: statistics.TotalUsers,
          TotalStudents: statistics.TotalStudents,
          TotalInstructors: statistics.TotalInstructors,
          TotalAdmins: statistics.TotalAdmins,
          TotalCourses: statistics.TotalCourses,
          ActiveCourses: statistics.ActiveCourses,
          TotalQuizzes: statistics.TotalQuizzes,
          PublishedQuizzes: statistics.PublishedQuizzes,
          SubmittedAttempts: statistics.SubmittedAttempts,
        },
      });
    } catch (error) {
      return next(error);
    }
  }
}

module.exports = DashboardController;
