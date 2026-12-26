-- 1. baze
IF DB_ID('ProductDb') IS NULL CREATE DATABASE ProductDb;
IF DB_ID('WorkOrderDb') IS NULL CREATE DATABASE WorkOrderDb;
GO

-- 2. login: ulaz u SQL Server
IF SUSER_ID('product_app') IS NULL
    CREATE LOGIN product_app WITH PASSWORD = '$(PRODUCT_DB_PASSWORD)';
IF SUSER_ID('work_order_app') IS NULL
    CREATE LOGIN work_order_app WITH PASSWORD = '$(WORK_ORDER_DB_PASSWORD)';
GO

-- 3. user: ulaz u svoju bazu
USE ProductDb;
IF USER_ID('product_app') IS NULL
BEGIN
    CREATE USER product_app FOR LOGIN product_app;
    ALTER ROLE db_owner ADD MEMBER product_app;
END
GO

USE WorkOrderDb;
IF USER_ID('work_order_app') IS NULL
BEGIN
    CREATE USER work_order_app FOR LOGIN work_order_app;
    ALTER ROLE db_owner ADD MEMBER work_order_app;
END
GO