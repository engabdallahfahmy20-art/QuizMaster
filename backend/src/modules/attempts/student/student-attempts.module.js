const StudentAttemptsRepository = require("./student-attempts.repository");
const StudentAnswersRepository = require("./answers/student-answers.repository");
const StudentViolationsRepository = require("./violations/student-violations.repository");

const StudentAttemptsService = require("./student-attempts.service");
const StudentAttemptsController = require("./student-attempts.controller");

const answersRepository = new StudentAnswersRepository();
const violationsRepository = new StudentViolationsRepository();

const repository = new StudentAttemptsRepository(
  answersRepository,
  violationsRepository,
);

const service = new StudentAttemptsService(repository);
const controller = new StudentAttemptsController(service);

module.exports = controller;
