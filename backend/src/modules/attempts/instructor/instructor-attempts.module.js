const InstructorAttemptsRepository = require("./instructor-attempts.repository");
const InstructorAttemptsService = require("./instructor-attempts.service");
const InstructorAttemptsController = require("./instructor-attempts.controller");

const repository = new InstructorAttemptsRepository();
const service = new InstructorAttemptsService(repository);
const controller = new InstructorAttemptsController(service);

module.exports = controller;
