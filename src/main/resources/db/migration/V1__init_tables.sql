/*==============================================================*/
/* Table: USER                                                  */
/*==============================================================*/
create table IF NOT EXISTS USER
(
    name               VARCHAR(255) NOT NULL,
    firstName          VARCHAR(255) NOT NULL,
    lastName           VARCHAR(255) NOT NULL,
    emailAddress       VARCHAR(255) NOT NULL,
    birthDate          date NOT NULL,
    registeredOn       date NOT NULL,
    organizationUnit   JSON NOT NULL,
    policy             JSON NOT NULL,
    primary key (name)
);

/*==============================================================*/
/* Table: RULE                                                  */
/*==============================================================*/
create table IF NOT EXISTS RULE
(
    id               VARCHAR(255) NOT NULL,
    name             VARCHAR(255) NOT NULL,
    value            VARCHAR(255) NOT NULL,
    ruleType         VARCHAR(255) NOT NULL,
    primary key (id)
);