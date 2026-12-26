class DashboardService {
  constructor(repository) {
    this.repository = repository;
  }

  async getDashboard() {
    return this.repository.getDashboardData();
  }
}

module.exports = DashboardService;
