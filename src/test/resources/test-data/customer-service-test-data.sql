-- Test data for CustomerService integration tests
INSERT INTO CUSTOMER (ID, FIRST_NAME, LAST_NAME, EMAIL, DATE_OF_BIRTH, PHONE_NUMBER, ADDRESS, CITY, POSTAL_CODE, COUNTRY, STATUS, CREATED, UPDATED)
VALUES
    (100, 'John', 'Doe', 'john.doe@test.com', '1990-01-01', '+47 123 45 678', 'Test Street 1', 'Oslo', '0123', 'Norway', 'ACTIVE', NOW(), NOW()),
    (101, 'Jane', 'Doe', 'jane.doe@test.com', '1992-02-02', '+47 234 56 789', 'Test Street 2', 'Bergen', '5000', 'Norway', 'ACTIVE', NOW(), NOW()),
    (102, 'James', 'Smith', 'james.smith@test.com', '1985-03-03', '+47 345 67 890', 'Test Street 3', 'Trondheim', '7000', 'Norway', 'INACTIVE', NOW(), NOW());

-- Reset sequence
ALTER SEQUENCE customer_id_seq RESTART WITH 200;
