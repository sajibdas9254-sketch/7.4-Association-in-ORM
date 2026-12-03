-- Assignment 7.4: run once in HeidiSQL as root.
-- appuser now needs to write transactions and, because JPA drops and creates
-- the tables (drop-and-create), also needs CREATE, DROP, ALTER, INDEX and REFERENCES.
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, ALTER, INDEX, REFERENCES
    ON currency_converter.* TO 'appuser'@'localhost';
FLUSH PRIVILEGES;
