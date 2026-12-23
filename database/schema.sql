/*
    QuizMaster Database Schema
    Portable SQL Server setup
    Based on the SQL Server schema extracted on 2026-12-23.

    Run this script on SQL Server.
    It creates QuizMaster if it does not exist.
    It does not insert test users or application data.
*/

USE [master];
GO

IF DB_ID(N'QuizMaster') IS NULL
BEGIN
    EXEC(N'CREATE DATABASE [QuizMaster]');
END;
GO

USE [QuizMaster];
GO

SET ANSI_NULLS ON;
GO
SET QUOTED_IDENTIFIER ON;
GO

/* =============================================
   TABLE: Users
============================================= */

CREATE TABLE [dbo].[Users]
(
    [UserId] INT IDENTITY(1,1) NOT NULL,
    [FullName] NVARCHAR(100) NOT NULL,
    [Email] NVARCHAR(255) NOT NULL,
    [PasswordHash] NVARCHAR(255) NOT NULL,
    [Role] NVARCHAR(20) NOT NULL,
    [IsActive] BIT NOT NULL,
    [CreatedAt] DATETIME2(7) NOT NULL,

    CONSTRAINT [PK_Users]
        PRIMARY KEY CLUSTERED ([UserId] ASC),

    CONSTRAINT [UQ_Users_Email]
        UNIQUE NONCLUSTERED ([Email] ASC),

    CONSTRAINT [CK_Users_Role]
        CHECK ([Role] = 'Admin' OR [Role] = 'Instructor' OR [Role] = 'Student')
);
GO

/* =============================================
   TABLE: StudentProfiles
============================================= */

CREATE TABLE [dbo].[StudentProfiles]
(
    [StudentProfileId] INT IDENTITY(1,1) NOT NULL,
    [UserId] INT NOT NULL,
    [Age] INT NULL,
    [AcademicYear] NVARCHAR(50) NULL,
    [College] NVARCHAR(150) NULL,
    [Department] NVARCHAR(150) NULL,
    [Specialization] NVARCHAR(150) NULL,
    [PhoneNumber] NVARCHAR(30) NULL,

    CONSTRAINT [PK_StudentProfiles]
        PRIMARY KEY CLUSTERED ([StudentProfileId] ASC),

    CONSTRAINT [UQ_StudentProfiles_UserId]
        UNIQUE NONCLUSTERED ([UserId] ASC)
);
GO

/* =============================================
   TABLE: InstructorProfiles
============================================= */

CREATE TABLE [dbo].[InstructorProfiles]
(
    [InstructorProfileId] INT IDENTITY(1,1) NOT NULL,
    [UserId] INT NOT NULL,
    [College] NVARCHAR(150) NULL,
    [Department] NVARCHAR(150) NULL,
    [Specialization] NVARCHAR(150) NULL,
    [AcademicDegree] NVARCHAR(100) NULL,
    [PhoneNumber] NVARCHAR(30) NULL,
    [IsApproved] BIT NOT NULL,
    [ApprovedAt] DATETIME2(7) NULL,
    [ApprovedBy] INT NULL,

    CONSTRAINT [PK_InstructorProfiles]
        PRIMARY KEY CLUSTERED ([InstructorProfileId] ASC),

    CONSTRAINT [UQ_InstructorProfiles_UserId]
        UNIQUE NONCLUSTERED ([UserId] ASC)
);
GO

/* =============================================
   TABLE: AdminActivities
============================================= */

CREATE TABLE [dbo].[AdminActivities]
(
    [ActivityId] BIGINT IDENTITY(1,1) NOT NULL,
    [ActorUserId] INT NULL,
    [ActorName] NVARCHAR(100) NOT NULL,
    [ActorRole] NVARCHAR(20) NOT NULL,
    [ActivityType] NVARCHAR(50) NOT NULL,
    [Description] NVARCHAR(500) NOT NULL,
    [RelatedEntityType] NVARCHAR(50) NULL,
    [RelatedEntityId] INT NULL,
    [CreatedAt] DATETIME2(7) NOT NULL,

    CONSTRAINT [PK_AdminActivities]
        PRIMARY KEY CLUSTERED ([ActivityId] ASC)
);
GO

/* =============================================
   TABLE: Courses
============================================= */

CREATE TABLE [dbo].[Courses]
(
    [CourseId] INT IDENTITY(1,1) NOT NULL,
    [InstructorId] INT NOT NULL,
    [CourseName] NVARCHAR(150) NOT NULL,
    [JoinCode] NVARCHAR(20) NOT NULL,
    [CreatedAt] DATETIME2(7) NOT NULL,
    [IsActive] BIT NOT NULL,

    CONSTRAINT [PK_Courses]
        PRIMARY KEY CLUSTERED ([CourseId] ASC),

    CONSTRAINT [UQ_Courses_JoinCode]
        UNIQUE NONCLUSTERED ([JoinCode] ASC)
);
GO

/* =============================================
   TABLE: Enrollments
============================================= */

CREATE TABLE [dbo].[Enrollments]
(
    [EnrollmentId] INT IDENTITY(1,1) NOT NULL,
    [StudentId] INT NOT NULL,
    [CourseId] INT NOT NULL,
    [EnrolledAt] DATETIME2(7) NOT NULL,

    CONSTRAINT [PK_Enrollments]
        PRIMARY KEY CLUSTERED ([EnrollmentId] ASC),

    CONSTRAINT [UQ_Enrollments_Student_Course]
        UNIQUE NONCLUSTERED ([StudentId] ASC, [CourseId] ASC)
);
GO

/* =============================================
   TABLE: Quizzes
============================================= */

CREATE TABLE [dbo].[Quizzes]
(
    [QuizId] INT IDENTITY(1,1) NOT NULL,
    [CourseId] INT NOT NULL,
    [Title] NVARCHAR(150) NOT NULL,
    [Description] NVARCHAR(500) NULL,
    [DurationMinutes] INT NOT NULL,
    [AllowMultipleAttempts] BIT NOT NULL,
    [IsPublished] BIT NOT NULL,
    [CreatedAt] DATETIME2(7) NOT NULL,

    CONSTRAINT [PK_Quizzes]
        PRIMARY KEY CLUSTERED ([QuizId] ASC),

    CONSTRAINT [CK_Quizzes_DurationMinutes]
        CHECK ([DurationMinutes] > 0)
);
GO

/* =============================================
   TABLE: Questions
============================================= */

CREATE TABLE [dbo].[Questions]
(
    [QuestionId] INT IDENTITY(1,1) NOT NULL,
    [QuizId] INT NOT NULL,
    [QuestionText] NVARCHAR(MAX) NOT NULL,
    [QuestionType] NVARCHAR(20) NOT NULL,
    [Points] DECIMAL(6,2) NOT NULL,
    [QuestionOrder] INT NOT NULL,

    CONSTRAINT [PK_Questions]
        PRIMARY KEY CLUSTERED ([QuestionId] ASC),

    CONSTRAINT [UQ_Questions_Quiz_Order]
        UNIQUE NONCLUSTERED ([QuizId] ASC, [QuestionOrder] ASC),

    CONSTRAINT [CK_Questions_Points]
        CHECK ([Points] > 0),

    CONSTRAINT [CK_Questions_QuestionType]
        CHECK ([QuestionType] = 'Essay'
            OR [QuestionType] = 'TrueFalse'
            OR [QuestionType] = 'MCQ')
);
GO

/* =============================================
   TABLE: Options
============================================= */

CREATE TABLE [dbo].[Options]
(
    [OptionId] INT IDENTITY(1,1) NOT NULL,
    [QuestionId] INT NOT NULL,
    [OptionText] NVARCHAR(500) NOT NULL,
    [IsCorrect] BIT NOT NULL,

    CONSTRAINT [PK_Options]
        PRIMARY KEY CLUSTERED ([OptionId] ASC)
);
GO

/* =============================================
   TABLE: Attempts
============================================= */

CREATE TABLE [dbo].[Attempts]
(
    [AttemptId] INT IDENTITY(1,1) NOT NULL,
    [QuizId] INT NOT NULL,
    [StudentId] INT NOT NULL,
    [StartedAt] DATETIME2(7) NOT NULL,
    [SubmittedAt] DATETIME2(7) NULL,
    [Score] DECIMAL(8,2) NULL,
    [IsSubmitted] BIT NOT NULL,
    [GradingStatus] NVARCHAR(20) NOT NULL,
    [IsViolation] BIT NOT NULL,
    [ViolationReason] NVARCHAR(200) NULL,
    [ViolatedAt] DATETIME2(7) NULL,

    CONSTRAINT [PK_Attempts]
        PRIMARY KEY CLUSTERED ([AttemptId] ASC),

    CONSTRAINT [CK_Attempts_GradingStatus]
        CHECK ([GradingStatus] = 'Graded' OR [GradingStatus] = 'Pending')
);
GO

/* =============================================
   TABLE: AttemptAnswers
============================================= */

CREATE TABLE [dbo].[AttemptAnswers]
(
    [AttemptAnswerId] INT IDENTITY(1,1) NOT NULL,
    [AttemptId] INT NOT NULL,
    [QuestionId] INT NOT NULL,
    [SelectedOptionId] INT NULL,
    [IsCorrect] BIT NULL,
    [PointsEarned] DECIMAL(6,2) NULL,
    [AnsweredAt] DATETIME2(7) NOT NULL,
    [TextAnswer] NVARCHAR(MAX) NULL,
    [IsGraded] BIT NOT NULL,
    [GradedAt] DATETIME2(7) NULL,

    CONSTRAINT [PK_AttemptAnswers]
        PRIMARY KEY CLUSTERED ([AttemptAnswerId] ASC),

    CONSTRAINT [UQ_AttemptAnswers_Attempt_Question]
        UNIQUE NONCLUSTERED ([AttemptId] ASC, [QuestionId] ASC)
);
GO

/* =============================================
   DEFAULT CONSTRAINTS
============================================= */

ALTER TABLE [dbo].[AdminActivities]
    ADD DEFAULT (SYSUTCDATETIME()) FOR [CreatedAt];
GO

ALTER TABLE [dbo].[AttemptAnswers]
    ADD DEFAULT (SYSDATETIME()) FOR [AnsweredAt];
GO

ALTER TABLE [dbo].[AttemptAnswers]
    ADD CONSTRAINT [DF_AttemptAnswers_IsGraded]
    DEFAULT ((0)) FOR [IsGraded];
GO

ALTER TABLE [dbo].[Attempts]
    ADD DEFAULT (SYSDATETIME()) FOR [StartedAt];
GO

ALTER TABLE [dbo].[Attempts]
    ADD DEFAULT ((0)) FOR [IsSubmitted];
GO

ALTER TABLE [dbo].[Attempts]
    ADD CONSTRAINT [DF_Attempts_GradingStatus]
    DEFAULT ('Pending') FOR [GradingStatus];
GO

ALTER TABLE [dbo].[Attempts]
    ADD CONSTRAINT [DF_Attempts_IsViolation]
    DEFAULT ((0)) FOR [IsViolation];
GO

ALTER TABLE [dbo].[Courses]
    ADD DEFAULT (SYSDATETIME()) FOR [CreatedAt];
GO

ALTER TABLE [dbo].[Courses]
    ADD CONSTRAINT [DF_Courses_IsActive]
    DEFAULT ((1)) FOR [IsActive];
GO

ALTER TABLE [dbo].[Enrollments]
    ADD DEFAULT (SYSDATETIME()) FOR [EnrolledAt];
GO

ALTER TABLE [dbo].[InstructorProfiles]
    ADD DEFAULT ((0)) FOR [IsApproved];
GO

ALTER TABLE [dbo].[Options]
    ADD DEFAULT ((0)) FOR [IsCorrect];
GO

ALTER TABLE [dbo].[Questions]
    ADD DEFAULT ((1)) FOR [Points];
GO

ALTER TABLE [dbo].[Quizzes]
    ADD DEFAULT ((0)) FOR [AllowMultipleAttempts];
GO

ALTER TABLE [dbo].[Quizzes]
    ADD DEFAULT ((0)) FOR [IsPublished];
GO

ALTER TABLE [dbo].[Quizzes]
    ADD DEFAULT (SYSDATETIME()) FOR [CreatedAt];
GO

ALTER TABLE [dbo].[Users]
    ADD DEFAULT ('Student') FOR [Role];
GO

ALTER TABLE [dbo].[Users]
    ADD DEFAULT ((1)) FOR [IsActive];
GO

ALTER TABLE [dbo].[Users]
    ADD DEFAULT (SYSDATETIME()) FOR [CreatedAt];
GO

/* =============================================
   FOREIGN KEYS
============================================= */

ALTER TABLE [dbo].[AdminActivities] WITH CHECK
    ADD CONSTRAINT [FK_AdminActivities_Users]
    FOREIGN KEY ([ActorUserId])
    REFERENCES [dbo].[Users] ([UserId]);
GO
ALTER TABLE [dbo].[AdminActivities]
    CHECK CONSTRAINT [FK_AdminActivities_Users];
GO

ALTER TABLE [dbo].[AttemptAnswers] WITH CHECK
    ADD CONSTRAINT [FK_AttemptAnswers_Attempts]
    FOREIGN KEY ([AttemptId])
    REFERENCES [dbo].[Attempts] ([AttemptId]);
GO
ALTER TABLE [dbo].[AttemptAnswers]
    CHECK CONSTRAINT [FK_AttemptAnswers_Attempts];
GO

ALTER TABLE [dbo].[AttemptAnswers] WITH CHECK
    ADD CONSTRAINT [FK_AttemptAnswers_Options]
    FOREIGN KEY ([SelectedOptionId])
    REFERENCES [dbo].[Options] ([OptionId]);
GO
ALTER TABLE [dbo].[AttemptAnswers]
    CHECK CONSTRAINT [FK_AttemptAnswers_Options];
GO

ALTER TABLE [dbo].[AttemptAnswers] WITH CHECK
    ADD CONSTRAINT [FK_AttemptAnswers_Questions]
    FOREIGN KEY ([QuestionId])
    REFERENCES [dbo].[Questions] ([QuestionId]);
GO
ALTER TABLE [dbo].[AttemptAnswers]
    CHECK CONSTRAINT [FK_AttemptAnswers_Questions];
GO

ALTER TABLE [dbo].[Attempts] WITH CHECK
    ADD CONSTRAINT [FK_Attempts_Quizzes]
    FOREIGN KEY ([QuizId])
    REFERENCES [dbo].[Quizzes] ([QuizId]);
GO
ALTER TABLE [dbo].[Attempts]
    CHECK CONSTRAINT [FK_Attempts_Quizzes];
GO

ALTER TABLE [dbo].[Attempts] WITH CHECK
    ADD CONSTRAINT [FK_Attempts_Users]
    FOREIGN KEY ([StudentId])
    REFERENCES [dbo].[Users] ([UserId]);
GO
ALTER TABLE [dbo].[Attempts]
    CHECK CONSTRAINT [FK_Attempts_Users];
GO

ALTER TABLE [dbo].[Courses] WITH CHECK
    ADD CONSTRAINT [FK_Courses_Users]
    FOREIGN KEY ([InstructorId])
    REFERENCES [dbo].[Users] ([UserId]);
GO
ALTER TABLE [dbo].[Courses]
    CHECK CONSTRAINT [FK_Courses_Users];
GO

ALTER TABLE [dbo].[Enrollments] WITH CHECK
    ADD CONSTRAINT [FK_Enrollments_Courses]
    FOREIGN KEY ([CourseId])
    REFERENCES [dbo].[Courses] ([CourseId]);
GO
ALTER TABLE [dbo].[Enrollments]
    CHECK CONSTRAINT [FK_Enrollments_Courses];
GO

ALTER TABLE [dbo].[Enrollments] WITH CHECK
    ADD CONSTRAINT [FK_Enrollments_Users]
    FOREIGN KEY ([StudentId])
    REFERENCES [dbo].[Users] ([UserId]);
GO
ALTER TABLE [dbo].[Enrollments]
    CHECK CONSTRAINT [FK_Enrollments_Users];
GO

ALTER TABLE [dbo].[InstructorProfiles] WITH CHECK
    ADD CONSTRAINT [FK_InstructorProfiles_Admin]
    FOREIGN KEY ([ApprovedBy])
    REFERENCES [dbo].[Users] ([UserId]);
GO
ALTER TABLE [dbo].[InstructorProfiles]
    CHECK CONSTRAINT [FK_InstructorProfiles_Admin];
GO

ALTER TABLE [dbo].[InstructorProfiles] WITH CHECK
    ADD CONSTRAINT [FK_InstructorProfiles_Users]
    FOREIGN KEY ([UserId])
    REFERENCES [dbo].[Users] ([UserId]);
GO
ALTER TABLE [dbo].[InstructorProfiles]
    CHECK CONSTRAINT [FK_InstructorProfiles_Users];
GO

ALTER TABLE [dbo].[Options] WITH CHECK
    ADD CONSTRAINT [FK_Options_Questions]
    FOREIGN KEY ([QuestionId])
    REFERENCES [dbo].[Questions] ([QuestionId]);
GO
ALTER TABLE [dbo].[Options]
    CHECK CONSTRAINT [FK_Options_Questions];
GO

ALTER TABLE [dbo].[Questions] WITH CHECK
    ADD CONSTRAINT [FK_Questions_Quizzes]
    FOREIGN KEY ([QuizId])
    REFERENCES [dbo].[Quizzes] ([QuizId]);
GO
ALTER TABLE [dbo].[Questions]
    CHECK CONSTRAINT [FK_Questions_Quizzes];
GO

ALTER TABLE [dbo].[Quizzes] WITH CHECK
    ADD CONSTRAINT [FK_Quizzes_Courses]
    FOREIGN KEY ([CourseId])
    REFERENCES [dbo].[Courses] ([CourseId]);
GO
ALTER TABLE [dbo].[Quizzes]
    CHECK CONSTRAINT [FK_Quizzes_Courses];
GO

ALTER TABLE [dbo].[StudentProfiles] WITH CHECK
    ADD CONSTRAINT [FK_StudentProfiles_Users]
    FOREIGN KEY ([UserId])
    REFERENCES [dbo].[Users] ([UserId]);
GO
ALTER TABLE [dbo].[StudentProfiles]
    CHECK CONSTRAINT [FK_StudentProfiles_Users];
GO

/* =============================================
   INDEXES
============================================= */

CREATE NONCLUSTERED INDEX [IX_AdminActivities_CreatedAt]
ON [dbo].[AdminActivities] ([CreatedAt] DESC);
GO

ALTER TABLE [dbo].[StudentProfiles] WITH CHECK
ADD CONSTRAINT [CK_StudentProfiles_Age]
CHECK ([Age] IS NULL OR ([Age] >= 10 AND [Age] <= 100));
GO

/*
    END OF QUIZMASTER DATABASE SCHEMA
*/
