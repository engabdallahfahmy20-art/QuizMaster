const CoursesRepository = require("./courses.repository");
const CoursesService = require("./courses.service");
const CoursesController = require("./courses.controller");

const coursesRepository = new CoursesRepository();
const coursesService = new CoursesService(coursesRepository);
const coursesController = new CoursesController(coursesService);

module.exports = coursesController;
