class AuthService {
  constructor(authRepository, passwordHasher, jwtService) {
    this.authRepository = authRepository;
    this.passwordHasher = passwordHasher;
    this.jwtService = jwtService;
  }

  createAuthError(message, statusCode) {
    const error = new Error(message);
    error.statusCode = statusCode;
    return error;
  }

  async register(userData) {
    const email = userData.email.trim().toLowerCase();

    const existingUser = await this.authRepository.findByEmail(email);

    if (existingUser) {
      throw this.createAuthError("Email is already registered", 409);
    }

    const hashedPassword = await this.passwordHasher.hash(userData.password);

    try {
      return await this.authRepository.createStudent({
        fullName: userData.fullName.trim(),
        email,
        password: hashedPassword,
        age: userData.age,
        academicYear: userData.academicYear.trim(),
        college: userData.college.trim(),
        department: userData.department.trim(),
        specialization: userData.specialization.trim(),
        phoneNumber: userData.phoneNumber.trim(),
      });
    } catch (error) {
      if (error.number === 2601 || error.number === 2627) {
        throw this.createAuthError("Email is already registered", 409);
      }

      throw error;
    }
  }

  async login(credentials) {
    const email = credentials.email.trim().toLowerCase();

    const user = await this.authRepository.findByEmail(email);

    if (!user) {
      throw this.createAuthError("Invalid email or password", 401);
    }

    const isPasswordValid = await this.passwordHasher.compare(
      credentials.password,
      user.password,
    );

    if (!isPasswordValid) {
      throw this.createAuthError("Invalid email or password", 401);
    }

    if (!user.isActive) {
      throw this.createAuthError("Your account is disabled", 403);
    }

    const token = this.jwtService.generateToken({
      userId: user.id,
      role: user.role,
    });

    return {
      token,
      user: {
        id: user.id,
        name: user.name,
        email: user.email,
        role: user.role,
        isApproved: Boolean(user.isApproved),
      },
    };
  }
}

module.exports = AuthService;
