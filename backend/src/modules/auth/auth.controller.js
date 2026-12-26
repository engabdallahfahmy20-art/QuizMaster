class AuthController {
  constructor(authService) {
    this.authService = authService;
  }

  register = async (req, res, next) => {
    try {
      const user = await this.authService.register(req.body);

      return res.status(201).json({
        message: "Student account created successfully",
        user: {
          UserId: user.id,
          FullName: user.name,
          Email: user.email,
          Role: user.role,
        },
      });
    } catch (error) {
      next(error);
    }
  };

  login = async (req, res, next) => {
    try {
      const result = await this.authService.login(req.body);

      return res.status(200).json({
        message: "Login successful",
        token: result.token,
        user: {
          userId: result.user.id,
          fullName: result.user.name,
          email: result.user.email,
          role: result.user.role,
          isApproved: result.user.isApproved,
        },
      });
    } catch (error) {
      next(error);
    }
  };
}

module.exports = AuthController;
