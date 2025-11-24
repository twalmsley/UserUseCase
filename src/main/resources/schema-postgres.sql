-- PostgreSQL DDL for Entity classes
-- RegisteredPerson
CREATE TABLE RegisteredPerson (
    uuid UUID NOT NULL,
    beginning TIMESTAMP WITH TIME ZONE NOT NULL,
    ending TIMESTAMP WITH TIME ZONE NOT NULL,
    PRIMARY KEY (uuid)
);
-- UserAccount
CREATE TABLE UserAccount (
    uuid UUID NOT NULL,
    beginning TIMESTAMP WITH TIME ZONE NOT NULL,
    ending TIMESTAMP WITH TIME ZONE NOT NULL,
    PRIMARY KEY (uuid)
);
-- PersonAccount
CREATE TABLE PersonAccount (
    uuid UUID NOT NULL,
    beginning TIMESTAMP WITH TIME ZONE NOT NULL,
    ending TIMESTAMP WITH TIME ZONE NOT NULL,
    owner_uuid UUID NOT NULL,
    owns_uuid UUID NOT NULL,
    PRIMARY KEY (uuid),
    CONSTRAINT FK_PersonAccount_Owner FOREIGN KEY (owner_uuid) REFERENCES RegisteredPerson(uuid),
    CONSTRAINT FK_PersonAccount_Owns FOREIGN KEY (owns_uuid) REFERENCES UserAccount(uuid)
);
-- PersonFullName
CREATE TABLE PersonFullName (
    uuid UUID NOT NULL,
    "value" VARCHAR(255) NOT NULL,
    PRIMARY KEY (uuid)
);
-- HasFullName
CREATE TABLE HasFullName (
    uuid UUID NOT NULL,
    beginning TIMESTAMP WITH TIME ZONE NOT NULL,
    ending TIMESTAMP WITH TIME ZONE NOT NULL,
    name_uuid UUID NOT NULL,
    person_uuid UUID NOT NULL,
    PRIMARY KEY (uuid),
    CONSTRAINT FK_HasFullName_Name FOREIGN KEY (name_uuid) REFERENCES PersonFullName(uuid),
    CONSTRAINT FK_HasFullName_Person FOREIGN KEY (person_uuid) REFERENCES RegisteredPerson(uuid)
);
-- UserAccountHandle
CREATE TABLE UserAccountHandle (
    uuid UUID NOT NULL,
    "value" VARCHAR(255) NOT NULL,
    PRIMARY KEY (uuid)
);
-- HasAccountHandle
CREATE TABLE HasAccountHandle (
    uuid UUID NOT NULL,
    beginning TIMESTAMP WITH TIME ZONE NOT NULL,
    ending TIMESTAMP WITH TIME ZONE NOT NULL,
    handle_uuid UUID NOT NULL,
    account_uuid UUID NOT NULL,
    PRIMARY KEY (uuid),
    CONSTRAINT FK_HasAccountHandle_Handle FOREIGN KEY (handle_uuid) REFERENCES UserAccountHandle(uuid),
    CONSTRAINT FK_HasAccountHandle_Account FOREIGN KEY (account_uuid) REFERENCES UserAccount(uuid)
);
-- UserAccountPassword
CREATE TABLE UserAccountPassword (
    uuid UUID NOT NULL,
    beginning TIMESTAMP WITH TIME ZONE NOT NULL,
    ending TIMESTAMP WITH TIME ZONE NOT NULL,
    "value" VARCHAR(255) NOT NULL,
    PRIMARY KEY (uuid)
);
-- HasAccountPassword
CREATE TABLE HasAccountPassword (
    uuid UUID NOT NULL,
    beginning TIMESTAMP WITH TIME ZONE NOT NULL,
    ending TIMESTAMP WITH TIME ZONE NOT NULL,
    account_uuid UUID NOT NULL,
    password_uuid UUID NOT NULL,
    PRIMARY KEY (uuid),
    CONSTRAINT FK_HasAccountPassword_Account FOREIGN KEY (account_uuid) REFERENCES UserAccount(uuid),
    CONSTRAINT FK_HasAccountPassword_Password FOREIGN KEY (password_uuid) REFERENCES UserAccountPassword(uuid)
);
-- UserAccountSession
CREATE TABLE UserAccountSession (
    uuid UUID NOT NULL,
    beginning TIMESTAMP WITH TIME ZONE NOT NULL,
    ending TIMESTAMP WITH TIME ZONE NOT NULL,
    PRIMARY KEY (uuid)
);
-- HasAccountSession
CREATE TABLE HasAccountSession (
    uuid UUID NOT NULL,
    beginning TIMESTAMP WITH TIME ZONE NOT NULL,
    ending TIMESTAMP WITH TIME ZONE NOT NULL,
    account_uuid UUID NOT NULL,
    session_uuid UUID NOT NULL,
    PRIMARY KEY (uuid),
    CONSTRAINT FK_HasAccountSession_Account FOREIGN KEY (account_uuid) REFERENCES UserAccount(uuid),
    CONSTRAINT FK_HasAccountSession_Session FOREIGN KEY (session_uuid) REFERENCES UserAccountSession(uuid)
);
-- UserAccountRole
CREATE TABLE UserAccountRole (
    uuid UUID NOT NULL,
    beginning TIMESTAMP WITH TIME ZONE NOT NULL,
    ending TIMESTAMP WITH TIME ZONE NOT NULL,
    "value" VARCHAR(255) NOT NULL,
    PRIMARY KEY (uuid)
);
-- HasAccountRole
CREATE TABLE HasAccountRole (
    uuid UUID NOT NULL,
    beginning TIMESTAMP WITH TIME ZONE NOT NULL,
    ending TIMESTAMP WITH TIME ZONE NOT NULL,
    account_uuid UUID NOT NULL,
    role_uuid UUID NOT NULL,
    PRIMARY KEY (uuid),
    CONSTRAINT FK_HasAccountRole_Account FOREIGN KEY (account_uuid) REFERENCES UserAccount(uuid),
    CONSTRAINT FK_HasAccountRole_Role FOREIGN KEY (role_uuid) REFERENCES UserAccountRole(uuid)
);