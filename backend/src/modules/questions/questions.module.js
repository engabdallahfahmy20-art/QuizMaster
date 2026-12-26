const QuestionsRepository = require("./questions.repository");
const QuestionsService = require("./questions.service");
const QuestionsController = require("./questions.controller");

const questionsRepository = new QuestionsRepository();

const questionsService = new QuestionsService(questionsRepository);

const questionsController = new QuestionsController(questionsService);

module.exports = questionsController;
