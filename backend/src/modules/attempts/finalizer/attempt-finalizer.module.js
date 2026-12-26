const AttemptFinalizerRepository = require("./attempt-finalizer.repository");

const AttemptFinalizerService = require("./attempt-finalizer.service");

const repository = new AttemptFinalizerRepository();
const service = new AttemptFinalizerService(repository);

module.exports = service;
