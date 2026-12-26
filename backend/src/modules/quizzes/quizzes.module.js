const QuizzesRepository = require("./quizzes.repository");
const QuizzesService = require("./quizzes.service");
const QuizzesController = require("./quizzes.controller");

const quizzesRepository = new QuizzesRepository();
const quizzesService = new QuizzesService(quizzesRepository);
const quizzesController = new QuizzesController(quizzesService);

module.exports = quizzesController;
