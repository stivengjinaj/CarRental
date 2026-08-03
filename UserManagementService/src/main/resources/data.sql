-- Sample Data for the 'users' table (Now includes 'role', 'driver_license_expiry_date', and 'date_of_birth')

-- User 1: John Doe (Customer)
INSERT INTO users (first_name, last_name, username, email, phone_number, address, reliability_score, role, driver_license_expiry_date, date_of_birth)
VALUES ('Lorenzo', 'Gaetani', 'lorenzo1', 'john.doe@example.com', '123-456-7890', '123 Main St, Anytown, USA', 85, 1, '2027-12-31', '1995-04-15');

-- User 2: Jane Smith (Customer)
INSERT INTO users (first_name, last_name, username, email, phone_number, address, reliability_score, role, driver_license_expiry_date, date_of_birth)
VALUES ('Jane', 'Smith', 'jane1', 'jane.smith@example.com', '987-654-3210', '456 Oak Ave, Othertown, USA', 92, 1, '2026-06-30', '1998-09-25');

-- User 3: Admin User (ADMIN)
INSERT INTO users (first_name, last_name, username, email, phone_number, address, reliability_score, role, driver_license_expiry_date, date_of_birth)
VALUES ('Stiven', 'Gjinaj', 'stiven1','admin@example.com', '555-555-5555', '789 Admin Rd, Corp City, USA', 101, 4, '2030-01-01', '1985-01-01');

-- Note: The following inserts assume the user IDs generated are 1, 2, and 3 respectively.
-- Adjust the 'customer_id' if your actual generated IDs differ.

-- Sample Data for the 'customer_preferences' table (linked to users)

-- Preferences for John Doe (User ID: 1)
INSERT INTO customer_preferences (customer_id, preference) VALUES (1, 'SUV');
INSERT INTO customer_preferences (customer_id, preference) VALUES (1, 'Automatic Transmission');

-- Preferences for Jane Smith (User ID: 2)
INSERT INTO customer_preferences (customer_id, preference) VALUES (1, 'Sedan');
INSERT INTO customer_preferences (customer_id, preference) VALUES (2, 'GPS Navigation');
INSERT INTO customer_preferences (customer_id, preference) VALUES (3, 'Fuel Efficient');