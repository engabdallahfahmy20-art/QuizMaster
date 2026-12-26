class UserStore {
  constructor() {
    this.users = [];
    this.nextId = 1;
  }

  async findById(id) {
    return this.users.find((user) => user.id === id) || null;
  }

  async findByEmail(email) {
    return this.users.find((user) => user.email === email) || null;
  }

  async create(userData) {
    const user = {
      id: this.nextId++,
      ...userData,
    };

    this.users.push(user);

    return user;
  }
}

module.exports = new UserStore();
