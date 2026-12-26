const StudentQuizStatsRepository = require("./student-quiz-stats.repository");
const StudentQuizStatsService = require("./student-quiz-stats.service");
const StudentQuizStatsController = require("./student-quiz-stats.controller");

const repository = new StudentQuizStatsRepository();
const service = new StudentQuizStatsService(repository);

module.exports = new StudentQuizStatsController(service);
