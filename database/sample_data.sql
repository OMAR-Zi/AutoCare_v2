USE autocare_db;

INSERT INTO vehicle (brand, model, registration_number, year, mileage, fuel_type)
VALUES
    ('Toyota', 'Corolla', 'ABC-101', 2021, 48500, 'Hybrid'),
    ('Volkswagen', 'Golf', 'XYZ-202', 2019, 72300, 'Diesel'),
    ('Tesla', 'Model 3', 'EV-303', 2023, 21500, 'Electric');

INSERT INTO maintenance
    (vehicle_id, category, description, maintenance_date, mileage, cost, next_due_mileage, next_due_date)
VALUES
    (1, 'Oil change', 'Engine oil and filter replacement', '2026-01-18', 42100, 89.90, 51100, '2026-07-18'),
    (1, 'Tires', 'Front tire replacement and wheel alignment', '2026-04-03', 46500, 320.00, NULL, NULL),
    (1, 'Brakes', 'Front brake pads and brake fluid inspection', '2026-09-12', 48200, 245.50, 68000, '2027-03-12'),
    (2, 'Oil change', 'Full synthetic oil and filter service', '2025-11-24', 68800, 112.40, 77800, '2026-05-24'),
    (2, 'Battery', '12V battery replacement', '2026-06-10', 71800, 179.99, NULL, '2028-06-10'),
    (3, 'Tires', 'Tire rotation and pressure calibration', '2026-02-20', 18500, 75.00, NULL, '2026-08-20'),
    (3, 'Brakes', 'Brake system diagnostic and rear brake inspection', '2026-08-28', 21300, 130.00, 40000, '2027-08-28');
