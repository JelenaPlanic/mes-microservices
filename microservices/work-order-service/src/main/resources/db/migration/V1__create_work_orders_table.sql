CREATE TABLE work_orders (
                             id         INT IDENTITY NOT NULL PRIMARY KEY,
                             product_id INT          NOT NULL,
                             quantity   INT          NOT NULL,
                             status     VARCHAR(20)  NOT NULL
                                 CHECK (status IN ('PLANNED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
);