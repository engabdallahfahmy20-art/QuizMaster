class InstructorsService {
  constructor(instructorsRepository, passwordHasher) {
    this.instructorsRepository = instructorsRepository;
    this.passwordHasher = passwordHasher;
  }

  async getAllInstructors() {
    return this.instructorsRepository.findAll();
  }

  async createInstructor(data, adminId) {
    const instructorData = {
      fullName: data.fullName.trim(),
      email: data.email.trim().toLowerCase(),
      college: data.college?.trim() || null,
      department: data.department?.trim() || null,
      specialization: data.specialization?.trim() || null,
      academicDegree: data.academicDegree?.trim() || null,
      phoneNumber: data.phoneNumber?.trim() || null,
    };

    const passwordHash = await this.passwordHasher.hash(data.password);

    try {
      return await this.instructorsRepository.create(
        instructorData,
        adminId,
        passwordHash,
      );
    } catch (error) {
      if (error.number === 2601 || error.number === 2627) {
        const conflictError = new Error("Email is already registered");
        conflictError.statusCode = 409;
        throw conflictError;
      }

      throw error;
    }
  }

  async updateInstructorStatus(instructorId, isActive, adminId) {
    const instructor = await this.instructorsRepository.updateStatus(
      instructorId,
      isActive,
      adminId,
    );

    if (!instructor) {
      const error = new Error("Instructor not found");
      error.statusCode = 404;
      throw error;
    }

    return instructor;
  }
}

module.exports = InstructorsService;
