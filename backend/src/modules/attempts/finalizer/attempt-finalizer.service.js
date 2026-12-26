class AttemptFinalizerService {
  constructor(repository) {
    this.repository = repository;
  }

  async finalizeExpiredAttempts(batchSize = 25) {
    return this.repository.finalizeExpiredAttempts(batchSize);
  }
}

module.exports = AttemptFinalizerService;
