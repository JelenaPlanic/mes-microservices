CREATE TABLE products (
                          id                 INT IDENTITY  NOT NULL PRIMARY KEY,
                          name               NVARCHAR(100) NOT NULL,
                          cycle_time_seconds INT           NOT NULL
);