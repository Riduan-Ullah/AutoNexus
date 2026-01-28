-- Insert Admin User
INSERT INTO customers (full_name, email, password, role, created_at, updated_at) 
VALUES ('System Admin', 'admin@gmail.com', 'admin', 'admin', NOW(), NOW());

-- To fix the password for the user mentioned in your request:
-- UPDATE customers SET password = 'user1' WHERE email = 'user1@gmail.com';
