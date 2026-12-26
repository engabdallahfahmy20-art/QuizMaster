class UsersController {
  constructor(usersService) {
    this.usersService = usersService;
  }

  getById = async (req, res, next) => {
    try {
      const user = await this.usersService.getUserById(Number(req.params.id));

      return res.status(200).json({
        success: true,
        data: user,
      });
    } catch (error) {
      next(error);
    }
  };
}

module.exports = UsersController;
