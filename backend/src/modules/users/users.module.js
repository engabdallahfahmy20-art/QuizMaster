const UsersRepository = require("./users.repository");
const UsersService = require("./users.service");
const UsersController = require("./users.controller");

// Dependencies
const usersRepository = new UsersRepository();

// Application layer
const usersService = new UsersService(usersRepository);

// HTTP layer
const usersController = new UsersController(usersService);

module.exports = {
  usersController,
};
