class UsersService {
  constructor(usersRepository) {
    this.usersRepository = usersRepository;
  }

  async getUserById(id) {
    const user = await this.usersRepository.findById(id);

    if (!user) {
      const error = new Error("User not found");
      error.statusCode = 404;
      throw error;
    }

    return {
      id: user.id,
      name: user.name,
      email: user.email,
    };
  }
}

module.exports = UsersService;
