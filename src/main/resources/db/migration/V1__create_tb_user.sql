CREATE TABLE tb_user (
                         id            uuid         PRIMARY KEY,
                         name          varchar(255) NOT NULL,
                         login         varchar(255) NOT NULL UNIQUE,
                         password_hash varchar(255) NOT NULL,
                         profile       varchar(255) NOT NULL,
                         active        boolean      NOT NULL
);