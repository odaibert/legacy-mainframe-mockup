-- Optional manual schema/seed for the ACCOUNTS table.
-- NOTE: AccountDao.ensureSchema() also creates and seeds this automatically
--       on application startup, so running this by hand is optional.

CREATE TABLE ACCOUNTS (
  ID      INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  OWNER   VARCHAR(60) NOT NULL,
  BALANCE DECIMAL(12,2) NOT NULL
);

INSERT INTO ACCOUNTS (OWNER, BALANCE) VALUES ('ACME Corp', 10450.75);
INSERT INTO ACCOUNTS (OWNER, BALANCE) VALUES ('Globex',      982.10);
INSERT INTO ACCOUNTS (OWNER, BALANCE) VALUES ('Initech',   57321.00);
