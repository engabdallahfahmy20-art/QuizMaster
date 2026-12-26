
IF OBJECT_ID(N'dbo.UserSessions', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.UserSessions
    (
        SessionId UNIQUEIDENTIFIER NOT NULL
            CONSTRAINT PK_UserSessions PRIMARY KEY
            DEFAULT NEWID(),

        UserId INT NOT NULL,

        FamilyId UNIQUEIDENTIFIER NOT NULL,

        RefreshTokenHash CHAR(64) NOT NULL,

        ExpiresAt DATETIME2(7) NOT NULL,

        CreatedAt DATETIME2(7) NOT NULL
            CONSTRAINT DF_UserSessions_CreatedAt
            DEFAULT SYSUTCDATETIME(),

        RevokedAt DATETIME2(7) NULL,

        ReplacedBySessionId UNIQUEIDENTIFIER NULL,

        CONSTRAINT FK_UserSessions_Users
            FOREIGN KEY (UserId)
            REFERENCES dbo.Users(UserId),

        CONSTRAINT FK_UserSessions_Replacement
            FOREIGN KEY (ReplacedBySessionId)
            REFERENCES dbo.UserSessions(SessionId),

        CONSTRAINT UQ_UserSessions_RefreshTokenHash
            UNIQUE (RefreshTokenHash)
    );

    CREATE INDEX IX_UserSessions_UserId_ExpiresAt
        ON dbo.UserSessions(UserId, ExpiresAt);

    CREATE INDEX IX_UserSessions_FamilyId
        ON dbo.UserSessions(FamilyId);
END;
GO
