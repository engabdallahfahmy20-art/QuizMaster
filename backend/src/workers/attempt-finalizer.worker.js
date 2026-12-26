class AttemptFinalizerWorker {
  constructor(service, options = {}) {
    this.service = service;
    this.batchSize = options.batchSize || 25;
    this.intervalMs = options.intervalMs || 5000;

    this.interval = null;
    this.isRunning = false;
    this.isStopping = false;
    this.currentRun = null;
  }

  start() {
    if (this.interval) {
      return;
    }

    this.isStopping = false;

    this.runOnce();

    this.interval = setInterval(() => {
      this.runOnce();
    }, this.intervalMs);

    console.log("Attempt finalizer worker started.");
  }

  async runOnce() {
    if (this.isRunning || this.isStopping) {
      return;
    }

    this.isRunning = true;

    this.currentRun = (async () => {
      try {
        const finalizedCount = await this.service.finalizeExpiredAttempts(
          this.batchSize,
        );

        if (finalizedCount > 0) {
          console.log(
            `Auto finalizer: ${finalizedCount} expired attempt(s) finalized.`,
          );
        }
      } catch (error) {
        console.error("Auto finalizer error:", error.message);
      } finally {
        this.isRunning = false;
        this.currentRun = null;
      }
    })();

    return this.currentRun;
  }

  async stop() {
    this.isStopping = true;

    if (this.interval) {
      clearInterval(this.interval);
      this.interval = null;
    }

    if (this.currentRun) {
      await this.currentRun;
    }

    console.log("Attempt finalizer worker stopped.");
  }
}

module.exports = AttemptFinalizerWorker;
