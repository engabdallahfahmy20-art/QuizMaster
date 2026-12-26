class ActivitiesController {
  constructor(service) {
    this.service = service;
    this.getActivities = this.getActivities.bind(this);
  }

  async getActivities(req, res, next) {
    try {
      const page = Number(req.query.page) || 1;
      const limit = Number(req.query.limit) || 20;

      if (
        !Number.isSafeInteger(page) ||
        !Number.isSafeInteger(limit) ||
        page < 1 ||
        limit < 1 ||
        limit > 100
      ) {
        return res.status(400).json({
          message: "Invalid pagination parameters",
        });
      }

      const result = await this.service.getActivities(page, limit);

      return res.status(200).json({
        activities: result.activities,
        pagination: {
          page,
          limit,
          totalCount: result.totalCount,
          totalPages: Math.ceil(result.totalCount / limit),
        },
      });
    } catch (error) {
      return next(error);
    }
  }
}

module.exports = ActivitiesController;
