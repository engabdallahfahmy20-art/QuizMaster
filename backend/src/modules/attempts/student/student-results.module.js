const StudentResultsRepository = require("./student-results.repository");
const StudentResultsService = require("./student-results.service");
const StudentResultsController = require("./student-results.controller");

const repository = new StudentResultsRepository();
const service = new StudentResultsService(repository);

module.exports = new StudentResultsController(service);
