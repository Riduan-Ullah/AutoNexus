-- Fix Admin Password
-- This will reset the admin password to plain text 'admin'.
-- Since we updated the system to support both hashed and plain text passwords, this will allow you to login immediately.
UPDATE customers 
SET password = 'admin' 
WHERE email = 'admin@gmail.com';
