const InstructorsRepository = require("./instructors.repository");
const InstructorsService = require("./instructors.service");
const InstructorsController = require("./instructors.controller");

const PasswordHasher = require("../../shared/security/passwordHasher");

const instructorsRepository = new InstructorsRepository();
const passwordHasher = new PasswordHasher();

const instructorsService = new InstructorsService(
  instructorsRepository,
  passwordHasher,
);

const instructorsController = new InstructorsController(instructorsService);

module.exports = instructorsController;
