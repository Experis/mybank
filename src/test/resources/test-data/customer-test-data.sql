-- Clean up existing data
DELETE FROM CUSTOMER;
ALTER SEQUENCE customer_id_seq RESTART WITH 1;

-- Insert test customers
INSERT INTO CUSTOMER (FIRST_NAME, LAST_NAME, EMAIL, DATE_OF_BIRTH, PHONE_NUMBER, ADDRESS, CITY, POSTAL_CODE, COUNTRY, STATUS, CREATED, UPDATED)
VALUES
    ('John', 'Doe', 'john.doe@example.com', '1985-06-15', '+47 123 45 678', 'Main Street 1', 'Oslo', '0123', 'Norway', 'ACTIVE', NOW(), NOW()),
    ('Jane', 'Doe', 'jane.doe@example.com', '1988-03-20', '+47 234 56 789', 'Main Street 2', 'Oslo', '0123', 'Norway', 'ACTIVE', NOW(), NOW()),
    ('Alice', 'Smith', 'alice.smith@example.com', '1990-12-10', '+47 345 67 890', 'Side Street 1', 'Bergen', '5000', 'Norway', 'PENDING_VERIFICATION', NOW(), NOW()),
    ('Bob', 'Johnson', 'bob.johnson@example.com', '1975-09-25', '+47 456 78 901', 'Ocean View 5', 'Trondheim', '7000', 'Norway', 'INACTIVE', NOW(), NOW());
