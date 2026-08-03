INSERT INTO car_model (
    brand, model, model_year, segment, num_doors, seating_capacity,
    luggage_capacity, category, engine_type, transmission_type, drivetrain,
    motor_displacement, air_conditioning, rental_price_per_day
) VALUES
    ( 'Toyota', 'Corolla', 2021, 'Compact', 4, 5, 470, 'Sedan', 'PETROL', 'AUTOMATIC', 'FWD', 1800, true, 45.0),
    ( 'Tesla', 'Model 3', 2023, 'Sedan', 4, 5, 425, 'Electric', 'ELECTRIC', 'AUTOMATIC', 'RWD', null, true, 75.0),
    ( 'Ford', 'Explorer', 2020, 'SUV', 5, 7, 515, 'SUV', 'DIESEL', 'AUTOMATIC', 'AWD', 3000, true, 65.0),
    ( 'BMW', 'X5', 2022, 'SUV', 5, 5, 550, 'Luxury', 'PETROL', 'AUTOMATIC', 'AWD', 2998, true, 85.0),
    ( 'Volkswagen', 'Golf', 2019, 'Compact', 4, 5, 380, 'Hatchback', 'DIESEL', 'MANUAL', 'FWD', 1600, false, 40.0);

INSERT INTO car_model_infotainment (car_model_id, infotainment_option) VALUES
(1, 'Bluetooth'), (1, 'Apple CarPlay'), (1, 'Android Auto'),
(2, 'Touchscreen'), (2, 'Voice Commands'), (2, 'Netflix Integration'),
(3, 'Navigation'), (3, 'Apple CarPlay'),
(4, 'Premium Sound'), (4, 'Gesture Control'),
(5, 'Radio'), (5, 'Bluetooth');

INSERT INTO car_model_safety (car_model_id, safety_feature) VALUES
(1, 'ABS'), (1, 'Airbags'), (1, 'Lane Assist'),
(2, 'Autopilot'), (2, 'Collision Avoidance'), (2, 'Emergency Braking'),
(3, 'Blind Spot Monitoring'), (3, 'Rear Cross Traffic Alert'),
(4, 'Parking Sensors'), (4, '360 Camera'), (4, 'Adaptive Cruise Control'),
(5, 'Airbags'), (5, 'ABS');


-- Vehicle 1: AVAILABLE, good condition
INSERT INTO vehicle (kilometers, license_plate, needs_cleaning, needs_repair, notes, status, vin, car_model_id)
VALUES (25500, 'AA123BB', false, false, 'Regular maintenance check done.', 'AVAILABLE', 'VIN00000EXAMPLE01', 2);

-- Vehicle 2: AVAILABLE, needs cleaning
INSERT INTO vehicle (kilometers, license_plate, needs_cleaning, needs_repair, notes, status, vin, car_model_id)
VALUES (89000, 'CC456DD', true, false, 'Interior needs vacuuming.', 'AVAILABLE', 'VIN00000EXAMPLE02', 3);

-- Vehicle 3: Needs repair, currently in MAINTENANCE
INSERT INTO vehicle (kilometers, license_plate, needs_cleaning, needs_repair, notes, status, vin, car_model_id)
VALUES (120300, 'EE789FF', false, true, 'Check engine light is on. Scheduled for diagnostics.', 'MAINTENANCE', 'VIN00000EXAMPLE03', 1);

-- Vehicle 4: High mileage, needs both cleaning and repair (MAINTENANCE)
INSERT INTO vehicle (kilometers, license_plate, needs_cleaning, needs_repair, notes, status, vin, car_model_id)
VALUES (185650, 'GG012HH', true, true, 'Requires full detailing. Brake pads need replacement.', 'MAINTENANCE', 'VIN00000EXAMPLE04', 4);

-- Vehicle 5: Low mileage, currently RENTED
INSERT INTO vehicle (kilometers, license_plate, needs_cleaning, needs_repair, notes, status, vin, car_model_id)
VALUES (8720, 'JJ345KK', false, false, 'Rented until 2025-04-15.', 'RENTED', 'VIN00000EXAMPLE05', 1);

-- Vehicle 6: AVAILABLE, moderate mileage
INSERT INTO vehicle (kilometers, license_plate, needs_cleaning, needs_repair, notes, status, vin, car_model_id)
VALUES (61000, 'LL678MM', false, false, NULL, 'AVAILABLE', 'VIN00000EXAMPLE06', 5);

-- Sample maintenance records for vehicles 1 to 6
INSERT INTO maintenance_record (type, date, description, vehicle_id) VALUES
('Oil Change', '2024-12-15', 'Changed engine oil and filter', 1),
('Brake Inspection', '2025-01-10', 'Checked brake pads and discs', 1),
('Tire Rotation', '2025-02-20', 'Rotated all tires', 2),
('Battery Replacement', '2024-11-05', 'Replaced old battery', 2),
('Transmission Check', '2025-03-01', 'Transmission fluid check and flush', 3),
('AC Service', '2024-10-20', 'Recharged AC and checked coolant levels', 4),
('Engine Diagnostics', '2025-01-25', 'Checked engine codes and diagnostics', 5),
('Alignment', '2025-02-02', 'Performed wheel alignment', 5),
('Fuel System Cleaning', '2024-12-01', 'Injector and fuel system clean', 6),
('Spark Plug Replacement', '2025-01-15', 'Replaced spark plugs and wires', 6);


INSERT INTO note (content, author, date, vehicle_id) VALUES
('Checked tire pressure and everything looks good.', 'Alice', '2024-12-01', 1),
('Vehicle returned with low fuel.', 'Bob', '2024-12-05', 1),
('Cleaned interior and exterior.', 'Charlie', '2024-12-10', 3),
('Scheduled for regular maintenance next week.', 'Diana', '2024-12-15', 4),
('Brake pads may need replacing soon.', 'Eve', '2024-12-20', 5),
('Strange noise coming from engine.', 'Frank', '2024-12-25', 6),
('Customer reported a strong fuel smell.', 'Grace', '2025-01-03', 2),
('Tire replacement done.', 'Harry', '2025-01-07', 2),
('No issues found after diagnostics.', 'Isla', '2025-01-11', 3),
('Scheduled for repainting in two weeks.', 'Jack', '2025-01-15', 4);

-- Sample Data for the 'reservations' table (linked to users)

-- Reservations for John Doe (User ID: 1)
INSERT INTO reservations (username, vehicle_id, start_date, end_date, status, total_price, created_at)
VALUES ('jane1', 2, '2025-05-01', '2025-05-05', 'CONFIRMED',250.00, '2025-04-01');

INSERT INTO reservations (username, vehicle_id, start_date, end_date, status, total_price, created_at)
VALUES ('lorenzo1', 3, '2025-06-10', '2025-06-15','COMPLETED',300.50, '2025-04-01');

-- Reservation for Jane Smith (User ID: 2)
INSERT INTO reservations (username, vehicle_id, start_date, end_date, status, total_price, created_at)
VALUES ('stiven1', 5, '2025-04-20', '2025-04-24', 'CANCELLED',180.75, '2025-04-01');
