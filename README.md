# QuizMaster

**A Full-Stack Educational Quiz and Learning Management System**

QuizMaster is an educational platform designed to connect students, instructors, and administrators through a unified learning and assessment experience.

The project combines a native Android application, a modular RESTful backend, and a Microsoft SQL Server database to support course management, online quizzes, assessment submissions, performance tracking, and essay grading.

---

## Table of Contents

- [Overview](#overview)
- [Key Features](#key-features)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Project Structure](#project-structure)
- [Database](#database)
- [Backend Setup](#backend-setup)
- [Android Setup](#android-setup)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Build and APK](#build-and-apk)
- [Security Considerations](#security-considerations)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)

---

## Overview

QuizMaster provides a centralized environment for managing educational content and evaluating student performance.

The system supports three primary roles:

| Role | Responsibilities |
|---|---|
| Student | Browse courses, enroll, take quizzes, submit answers, and track results. |
| Instructor | Manage courses, create quizzes, manage questions, monitor student performance, and grade essay submissions. |
| Administrator | Manage platform activities, oversee courses, manage student accounts, and manage instructor accounts. |

The Android application communicates with the backend through RESTful HTTP APIs using JSON.

The backend handles authentication, authorization, application logic, and database operations.

---

## Key Features

### Student Features

- User registration and authentication.
- Browse available courses.
- Join and access courses.
- View enrolled courses.
- Browse available quizzes.
- Take online assessments.
- Submit quiz answers.
- View assessment results.
- Track academic progress.
- View previous quiz attempts.

### Instructor Features

- Instructor dashboard.
- Create and manage courses.
- View course details.
- Create and manage quizzes.
- Add and manage quiz questions.
- Publish and manage assessments.
- Review student submissions.
- Monitor student progress.
- View quiz results.
- Review essay submissions.
- Grade essay answers.

### Administrator Features

- Administrative dashboard.
- Monitor platform activities.
- View dashboard statistics.
- Manage student accounts.
- Manage instructor accounts.
- Create instructor accounts.
- Review and manage courses.
- View course details.

### Assessment Features

- Quiz attempt management.
- Answer submission.
- Automatic result processing.
- Essay submission and manual grading.
- Student result tracking.
- Background attempt finalization.

---

## Technology Stack

### Android Application

- Kotlin
- Jetpack Compose
- Material 3
- AndroidX
- MVVM architecture
- Retrofit
- OkHttp
- Gson
- Preferences DataStore
- Kotlin Coroutines and Android Lifecycle components

### Backend

- Node.js
- Express.js
- JavaScript (CommonJS)
- RESTful API architecture
- JSON Web Tokens (JWT)
- bcryptjs
- Microsoft SQL Server integration
- mssql
- msnodesqlv8
- Swagger / OpenAPI
- dotenv

### Database

- Microsoft SQL Server
- SQL Server LocalDB for local development
- Relational database schema
- Primary and foreign key relationships
- Database constraints and indexes

### Development Tools

- Android Studio
- Gradle
- Node.js and npm
- SQL Server Management Studio (SSMS)
- Microsoft ODBC Driver 18 for SQL Server
- Git and GitHub

---

## System Architecture

QuizMaster follows a client-server architecture with separated application responsibilities.

```text
+--------------------------------------------------+
|                ANDROID APPLICATION               |
|                                                  |
|       Kotlin + Jetpack Compose + MVVM             |
|                                                  |
|  UI Screens -> ViewModels -> Repositories         |
+-------------------------+------------------------+
                          |
                          | HTTP / JSON
                          |
                          v
+--------------------------------------------------+
|                  NODE.JS BACKEND                  |
|                                                  |
|                    Express.js                    |
|                                                  |
|  Routes -> Controllers -> Services / Use Cases   |
|                         |                        |
|                         v                        |
|                    Repositories                  |
|                         |                        |
|              Authentication / Security           |
+-------------------------+------------------------+
                          |
                          | SQL
                          |
                          v
+--------------------------------------------------+
|               MICROSOFT SQL SERVER               |
|                                                  |
| Users | Courses | Quizzes | Questions             |
| Attempts | Answers | Enrollments | Profiles       |
+--------------------------------------------------+
```

### Architectural Principles

The backend is organized into feature-based modules, separating routing, controllers, services, repositories, and validation responsibilities.

The Android application separates UI rendering, ViewModels, data repositories, local storage, and remote API communication.

The architecture aims to improve:

- Maintainability.
- Separation of concerns.
- Reusability.
- Testability.
- Clear responsibility boundaries.
- Consistency between application layers.

---

## Project Structure

```text
QuizMaster/
│
├── android/
│   ├── app/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/com/example/quizmaster/
│   │   │   │   │   ├── data/
│   │   │   │   │   │   ├── local/
│   │   │   │   │   │   └── remote/
│   │   │   │   │   ├── model/
│   │   │   │   │   ├── ui/
│   │   │   │   │   │   ├── navigation/
│   │   │   │   │   │   ├── screens/
│   │   │   │   │   │   └── theme/
│   │   │   │   │   ├── viewmodel/
│   │   │   │   │   └── MainActivity.kt
│   │   │   │   └── AndroidManifest.xml
│   │   │   ├── test/
│   │   │   └── androidTest/
│   │   └── build.gradle.kts
│   ├── gradle/
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   └── gradlew.bat
│
├── backend/
│   ├── src/
│   │   ├── config/
│   │   ├── middlewares/
│   │   ├── modules/
│   │   │   ├── admin/
│   │   │   ├── attempts/
│   │   │   ├── auth/
│   │   │   ├── courses/
│   │   │   ├── instructors/
│   │   │   ├── questions/
│   │   │   ├── quizzes/
│   │   │   ├── system/
│   │   │   └── users/
│   │   ├── routes/
│   │   ├── shared/
│   │   │   ├── persistence/
│   │   │   └── security/
│   │   ├── workers/
│   │   ├── app.js
│   │   └── server.js
│   ├── .env.example
│   ├── package.json
│   └── package-lock.json
│
├── database/
│   └── schema.sql
│
├── .gitignore
└── README.md
```

---

## Database

QuizMaster uses Microsoft SQL Server as its relational database management system.

The database schema is maintained in:

```text
database/schema.sql
```

The SQL script creates the `QuizMaster` database if it does not already exist and defines the application's core tables.

### Main Database Tables

| Table | Purpose |
|---|---|
| Users | User accounts, credentials, roles, and account status. |
| StudentProfiles | Student-specific profile information. |
| InstructorProfiles | Instructor-specific profile information. |
| AdminActivities | Administrative activity records. |
| Courses | Educational course information. |
| Enrollments | Student course enrollment records. |
| Quizzes | Quiz and assessment information. |
| Questions | Quiz questions. |
| Options | Multiple-choice question options. |
| Attempts | Student quiz attempts. |
| AttemptAnswers | Submitted answers for quiz attempts. |

### Database Setup

The current local development configuration uses:

- SQL Server LocalDB.
- Instance: `(localdb)\MSSQLLocalDB`
- Database: `QuizMaster`
- ODBC Driver: `ODBC Driver 18 for SQL Server`
- Windows trusted connection.

Make sure SQL Server LocalDB and Microsoft ODBC Driver 18 are installed.

Start the LocalDB instance from PowerShell or Command Prompt:

```powershell
sqllocaldb info
sqllocaldb start MSSQLLocalDB
```

Then open SQL Server Management Studio or another SQL Server client.

Execute the following script:

```text
database/schema.sql
```

The script creates the database and its tables.

**Important:** The schema script does not create test users or insert application data. User accounts must be created through the application's supported registration and administrative workflows.

---

## Backend Setup

### Prerequisites

Install the following:

- Node.js 22 or a compatible newer version.
- npm.
- Microsoft SQL Server LocalDB or a compatible SQL Server instance.
- Microsoft ODBC Driver 18 for SQL Server.

### 1. Clone the Repository

```bash
git clone https://github.com/engabdallahfahmy20-art/QuizMaster.git
```

Navigate to the project:

```bash
cd QuizMaster
```

### 2. Navigate to the Backend

```bash
cd backend
```

### 3. Install Dependencies

```bash
npm install
```

### 4. Configure Environment Variables

Create a local `.env` file inside the `backend` directory.

You can copy the example configuration:

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

**Windows Command Prompt:**

```cmd
copy .env.example .env
```

Open `backend/.env` and configure the values:

```env
NODE_ENV=development
PORT=5000

JWT_SECRET=replace_with_a_random_secret_at_least_32_characters_long
JWT_EXPIRES_IN=1d
```

Generate a secure JWT secret using Node.js:

```bash
node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"
```

Copy the generated value into `JWT_SECRET`.

**Security requirement:** The backend requires a JWT secret containing at least 32 characters.

Never commit your real `.env` file to GitHub.

### 5. Configure the Database Connection

The database connection configuration is located at:

```text
backend/src/config/database.js
```

The default development configuration uses:

```text
Server:   (localdb)\MSSQLLocalDB
Database: QuizMaster
Driver:   ODBC Driver 18 for SQL Server
```

The current implementation uses a Windows trusted connection.

If you use a different SQL Server instance, update the database configuration accordingly.

### 6. Start the Backend

Production-style local start:

```bash
npm start
```

Development mode with automatic restart:

```bash
npm run dev
```

Run these commands from the `backend` directory.

The API listens on port `5000` by default.

### 7. Verify the Backend

Open:

```text
http://localhost:5000/api/health
```

A successful response should indicate that the API is healthy.

---

## Android Setup

### Prerequisites

Install:

- Android Studio.
- Android SDK 37.
- JDK 17 or newer for the Gradle runtime.
- An Android emulator or a physical Android device.

The project currently uses:

| Setting | Version / Value |
|---|---|
| Language | Kotlin |
| UI Framework | Jetpack Compose |
| Android Gradle Plugin | 9.4.1 |
| Gradle Wrapper | 9.6.0 |
| Kotlin | 2.2.10 |
| Compile SDK | 37 |
| Target SDK | 36 |
| Minimum SDK | 24 |
| Java Compatibility | 11 |

### 1. Open the Android Project

Open Android Studio.

Select:

```text
Open
```

Choose the project's:

```text
QuizMaster/android
```

directory.

Wait for Gradle synchronization to finish.

### 2. Configure the API Base URL

The Retrofit configuration is located at:

```text
android/app/src/main/java/com/example/quizmaster/data/remote/RetrofitClient.kt
```

#### Android Emulator

The default development URL is:

```kotlin
private const val BASE_URL = "http://10.0.2.2:5000/"
```

The `10.0.2.2` address allows the Android Emulator to communicate with a backend running on the development computer.

#### Physical Android Device

When running the application on a real device, replace the emulator address with the computer's local network IPv4 address:

```kotlin
private const val BASE_URL = "http://YOUR_COMPUTER_IP:5000/"
```

For example:

```kotlin
private const val BASE_URL = "http://192.168.1.10:5000/"
```

Replace the example address with the actual IPv4 address of your computer.

Make sure:

1. The computer and Android device are connected to the same local network.
2. The backend server is running.
3. Windows Firewall allows the required inbound connection on port `5000`.
4. The configured IP address is reachable from the Android device.

---

## Running the Application

For local development, both the backend and Android application must be configured correctly.

### Step 1: Start SQL Server LocalDB

```powershell
sqllocaldb start MSSQLLocalDB
```

### Step 2: Start the Backend

Open a terminal:

```powershell
cd backend
npm start
```

Keep the backend terminal running.

### Step 3: Run the Android Application

Open the Android project in Android Studio.

Select an emulator or connected Android device and run the application.

The Android application will communicate with the backend using the configured Retrofit base URL.

---

## API Documentation

QuizMaster provides interactive API documentation using Swagger and OpenAPI.

After starting the backend, open:

```text
http://localhost:5000/api-docs
```

### Main API Route Groups

| Route | Responsibility |
|---|---|
| `/api/auth` | Authentication and registration. |
| `/api/users` | User-related operations. |
| `/api/admin/instructors` | Instructor administration. |
| `/api/courses` | Course management and enrollment. |
| `/api/quizzes` | Quiz management. |
| `/api/questions` | Question management. |
| `/api/attempts` | Student attempts, results, and instructor assessment workflows. |
| `/api/admin` | Administrative operations. |

The exact available endpoints, request parameters, and response schemas are documented in the Swagger interface.

### Health Check

```http
GET /api/health
```

### API Base URL

```text
http://localhost:5000/api
```

---

## Testing

### Backend Tests

Navigate to the backend directory:

```bash
cd backend
```

Run:

```bash
npm test
```

The project uses Node.js's built-in test runner.

### Android Unit Tests and Debug Build

Navigate to the Android directory:

```powershell
cd android
```

Run the following command in Windows PowerShell:

```powershell
.\gradlew.bat clean testDebugUnitTest assembleDebug
```

This command:

1. Cleans previous build outputs.
2. Runs Android debug unit tests.
3. Compiles and packages the debug application.

A successful execution should finish with:

```text
BUILD SUCCESSFUL
```

---

## Build and APK

To generate a debug APK:

**Windows PowerShell:**

```powershell
cd android
.\gradlew.bat assembleDebug
```

The generated APK is located at:

```text
android/app/build/outputs/apk/debug/app-debug.apk
```

You can install this APK on a compatible Android device for testing.

**Note:** This is a debug build intended for development and testing, not a production-signed release.

---

## Security Considerations

QuizMaster includes several security mechanisms:

- JWT-based authentication.
- Password hashing using bcryptjs.
- Authentication middleware for protected endpoints.
- Role-based authorization.
- Account status checks.
- Secure token handling through Android Preferences DataStore.
- Authorization token attachment through an OkHttp interceptor.
- Redaction of the Authorization header in HTTP logging.

### Production Recommendations

Before deploying the application to a production environment:

- Use HTTPS for all API communication.
- Store secrets outside source control.
- Use a production-grade SQL Server instance.
- Review database permissions and access policies.
- Configure production environment variables securely.
- Disable unnecessary development logging.
- Review CORS policies.
- Use a production signing key for Android release builds.
- Avoid exposing database services directly to public networks.

The current Android development configuration permits cleartext HTTP traffic for local testing. Production deployments should use HTTPS and an appropriately secured network configuration.

---

## Troubleshooting

### Backend Cannot Connect to SQL Server

Check that LocalDB is installed and running:

```powershell
sqllocaldb info
sqllocaldb start MSSQLLocalDB
```

Also verify:

- The `QuizMaster` database exists.
- `database/schema.sql` was executed successfully.
- ODBC Driver 18 is installed.
- The database connection configuration matches your SQL Server instance.

### JWT_SECRET Configuration Error

Make sure:

- A `.env` file exists inside `backend`.
- `JWT_SECRET` is configured.
- The secret contains at least 32 characters.

Restart the backend after changing environment variables.

### Android Emulator Cannot Reach the Backend

Verify:

- The backend is running on port `5000`.
- The emulator uses `http://10.0.2.2:5000/`.
- The backend is listening on the expected port.

### Physical Device Cannot Reach the Backend

Verify:

- Both devices use the same local network.
- The Android base URL uses the computer's actual IPv4 address.
- Windows Firewall allows the connection.
- The backend is running.

### Gradle Command Is Not Recognized in PowerShell

Use:

```powershell
.\gradlew.bat
```

instead of:

```powershell
gradlew.bat
```

PowerShell requires the `.\` prefix to execute a script from the current directory.

---

## Contributing

Contributions, suggestions, and improvements are welcome.

When contributing:

1. Keep changes focused and modular.
2. Follow the existing project architecture.
3. Maintain consistency between the database, backend API, and Android application.
4. Validate request data and handle errors appropriately.
5. Run relevant tests before submitting changes.
6. Avoid committing generated build files, local configuration, or secrets.

---

## Repository

**GitHub:** [QuizMaster](https://github.com/engabdallahfahmy20-art/QuizMaster)

---

<p align="center">
  <strong>QuizMaster</strong><br>
  Learn. Practice. Evaluate.
</p>