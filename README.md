# QuizMaster

**QuizMaster** is a full-stack educational quiz and learning management system designed to connect students, instructors, and administrators through a unified platform.

The project consists of an Android mobile application, a RESTful backend API, and a Microsoft SQL Server database. It provides tools for course management, online assessments, quiz submissions, result tracking, and essay grading.

---

## Table of Contents

- [Project Overview](#project-overview)
- [User Roles and Features](#user-roles-and-features)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Project Structure](#project-structure)
- [Database](#database)
- [API Overview](#api-overview)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [Authentication and Security](#authentication-and-security)
- [Screenshots](#screenshots)

---

## Project Overview

QuizMaster provides an integrated environment for managing educational courses and assessments.

The platform supports three main user roles:

- **Students:** Join courses, take quizzes, submit answers, and track results.
- **Instructors:** Create courses and quizzes, manage questions, review student performance, and grade essay submissions.
- **Administrators:** Manage users, monitor platform activity, and oversee courses.

The Android application communicates with the backend through REST APIs, while the backend handles authentication, authorization, business logic, and database operations.

---

## User Roles and Features

### Student

- User registration and login.
- Browse available courses.
- Join courses.
- View enrolled courses.
- Access available quizzes.
- Take online quizzes.
- Submit quiz answers.
- View quiz results.
- Track learning progress.

### Instructor

- Instructor dashboard.
- Create and manage courses.
- Manage course details.
- Create and manage quizzes.
- Add and manage quiz questions.
- Publish quizzes.
- Review student results.
- Monitor student progress.
- View essay submissions.
- Grade essay answers.

### Administrator

- Admin dashboard.
- View platform activities.
- Monitor dashboard statistics.
- Manage student accounts.
- Manage instructor accounts.
- Create instructor accounts.
- Review and manage courses.
- View course details.

---

## Technology Stack

### Android Application

- Kotlin
- Jetpack Compose
- Material 3
- AndroidX
- Retrofit
- OkHttp
- Gson
- Preferences DataStore
- AndroidX Lifecycle

### Backend

- Node.js
- Express.js
- JavaScript
- RESTful API
- JSON Web Tokens (JWT)
- bcryptjs
- CORS
- dotenv

### Database

- Microsoft SQL Server
- SQL Server Node.js Driver (`mssql`)
- `msnodesqlv8`

---

## System Architecture

QuizMaster follows a client-server architecture.

```text
                 ANDROID APPLICATION
                   Kotlin / Compose
                         |
                         |
                    Retrofit API
                         |
                         |
                  REST API (JSON)
                         |
                         |
                  NODE.JS BACKEND
                     Express.js
                         |
              Authentication Middleware
                         |
                 Application Logic
                         |
                         |
                 MICROSOFT SQL SERVER
                         |
          Users / Courses / Quizzes / Attempts
```

### Communication Flow

1. The user interacts with the Android application.
2. The application sends HTTP requests to the backend using Retrofit.
3. The backend processes requests and validates authentication.
4. Database operations are executed through SQL Server.
5. The backend returns JSON responses.
6. The Android application displays the received data.

---

## Project Structure

```text
QuizMaster/
│
├── android/
│   ├── app/
│   │   └── src/
│   │       └── main/
│   │           ├── java/com/example/quizmaster/
│   │           │   ├── data/
│   │           │   │   ├── local/
│   │           │   │   ├── remote/
│   │           │   │   └── AppPreferences.kt
│   │           │   │
│   │           │   ├── ui/
│   │           │   │   ├── navigation/
│   │           │   │   ├── screens/
│   │           │   │   └── theme/
│   │           │   │
│   │           │   └── MainActivity.kt
│   │           │
│   │           └── AndroidManifest.xml
│   │
│   ├── build.gradle.kts
│   └── settings.gradle.kts
│
├── backend/
│   ├── src/
│   │   ├── middleware/
│   │   │   └── auth.js
│   │   │
│   │   ├── routes/
│   │   │   ├── auth.js
│   │   │   ├── courses.js
│   │   │   ├── quizzes.js
│   │   │   ├── questions.js
│   │   │   ├── attempts.js
│   │   │   └── admin.js
│   │   │
│   │   ├── scripts/
│   │   │   └── createAdmin.js
│   │   │
│   │   ├── db.js
│   │   └── index.js
│   │
│   ├── package.json
│   └── package-lock.json
│
└── database/
    └── schema.sql
```

---

## Database

QuizMaster uses **Microsoft SQL Server** as its relational database management system.

The supplied database schema includes the following main tables:

- `Users`
- `Courses`
- `Enrollments`
- `Quizzes`
- `Questions`
- `Options`
- `Attempts`
- `AttemptAnswers`

These tables support the main application workflows, including user management, course enrollment, quiz creation, question management, quiz attempts, and answer submissions.

The backend also contains operations for instructor and administrator workflows. Make sure the database schema includes all tables and columns required by the backend before deployment.

---

## API Overview

The backend is built with Express.js and organizes its endpoints into route groups.

| Endpoint | Description |
|---|---|
| `/api/auth` | User registration and authentication |
| `/api/courses` | Course management and enrollment |
| `/api/quizzes` | Quiz management |
| `/api/questions` | Quiz questions and options |
| `/api/attempts` | Quiz attempts, submissions, results, and grading |
| `/api/admin` | Administrative operations |

### API Status

The root endpoint:

```http
GET /
```

Returns an API status response indicating that the QuizMaster API is running.

---

## Getting Started

Follow these steps to set up the project locally.

### Prerequisites

Make sure you have installed:

- Android Studio
- Android SDK
- JDK compatible with the Gradle configuration
- Node.js
- npm
- Microsoft SQL Server
- ODBC Driver 17 for SQL Server

### 1. Clone the Repository

```bash
git clone https://github.com/engabdallahfahmy20-art/QuizMaster.git
```

Navigate to the project directory:

```bash
cd QuizMaster
```

### 2. Database Setup

1. Open Microsoft SQL Server.
2. Create a database named `QuizMaster`.
3. Open the supplied `database/schema.sql` file.
4. Review and execute the SQL script.
5. Make sure the database is accessible to the backend.

### 3. Backend Setup

Navigate to the backend directory:

```bash
cd backend
```

Install dependencies:

```bash
npm install
```

Create a `.env` file inside the backend directory:

```env
PORT=5000
JWT_SECRET=your_secure_jwt_secret
```

Start the backend:

```bash
npm start
```

For development mode:

```bash
npm run dev
```

The backend runs on port `5000` by default.

### 4. Android Application Setup

1. Open the `android` directory in Android Studio.
2. Allow Gradle to synchronize the project.
3. Make sure the backend server is running.
4. Verify the API base URL.
5. Run the application on an Android emulator or compatible device.

---

## Configuration

### Database Connection

The current backend database configuration is located in:

```text
backend/src/db.js
```

The supplied configuration uses:

```javascript
server: "(localdb)\\MSSQLLocalDB",
database: "QuizMaster",
driver: "ODBC Driver 17 for SQL Server"
```

It uses a trusted SQL Server connection.

If you use a different SQL Server instance, update the connection configuration accordingly.

### Android API Base URL

The Retrofit configuration is located in:

```text
android/app/src/main/java/com/example/quizmaster/data/remote/RetrofitClient.kt
```

The current base URL is:

```kotlin
private const val BASE_URL = "http://10.0.2.2:5000/"
```

`10.0.2.2` allows the Android Emulator to access a backend running on the development computer.

For a physical Android device or a remote server, replace this address with the appropriate reachable backend address.

---

## Authentication and Security

QuizMaster implements authentication and authorization through the backend.

Security-related technologies and mechanisms include:

- JSON Web Tokens (JWT).
- Password hashing using bcryptjs.
- Authentication middleware for protected API routes.
- Role-based authorization.
- Database-based user role and account status checks.
- Android token management using Preferences DataStore.
- OkHttp interceptor for attaching authentication tokens to API requests.

**Security Note:** Never commit real credentials, private keys, database passwords, or production JWT secrets to the repository. Use HTTPS and secure configuration for production deployments.

---

## Screenshots

Screenshots of the application can be added here to demonstrate its user interface and main features.

Suggested sections:

- Welcome and Authentication
- Student Dashboard
- Course Management
- Quiz Taking
- Quiz Results
- Instructor Dashboard
- Essay Grading
- Admin Dashboard

Example:

```markdown
![Student Dashboard](docs/screenshots/student-dashboard.png)
```

---

## Future Improvements

Potential areas for future development include:

- Additional reporting and analytics.
- Enhanced assessment tools.
- More detailed student performance insights.
- Improved deployment and production configuration.
- Additional automated tests.

---

## Repository

GitHub: [QuizMaster Repository](https://github.com/engabdallahfahmy20-art/QuizMaster)

---

<p align="center">
  <strong>QuizMaster — Learn, Practice, and Evaluate.</strong>
</p>
