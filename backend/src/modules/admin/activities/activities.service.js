class ActivitiesService {
  constructor(repository) {
    this.repository = repository;
  }

  async getActivities(page, limit) {
    return this.repository.findAll({ page, limit });
  }
}

module.exports = ActivitiesService;
