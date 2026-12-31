CREATE TABLE machines (
                          id     INT IDENTITY  NOT NULL PRIMARY KEY,
                          name   NVARCHAR(100) NOT NULL,
                          status VARCHAR(20)   NOT NULL
                              CHECK (status IN ('AVAILABLE', 'RUNNING', 'DOWN'))
);