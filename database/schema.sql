CREATE DATABASE IF NOT EXISTS autocare_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE autocare_db;

CREATE TABLE IF NOT EXISTS vehicle (
    id INT NOT NULL AUTO_INCREMENT,
    brand VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    registration_number VARCHAR(30) NOT NULL,
    year INT NOT NULL,
    mileage INT NOT NULL,
    fuel_type VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_vehicle_registration (registration_number),
    CONSTRAINT chk_vehicle_year CHECK (year BETWEEN 1886 AND 2100),
    CONSTRAINT chk_vehicle_mileage CHECK (mileage >= 0),
    CONSTRAINT chk_vehicle_fuel_type CHECK (
        fuel_type IN ('Petrol', 'Diesel', 'Hybrid', 'Electric')
    )
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS maintenance (
    id INT NOT NULL AUTO_INCREMENT,
    vehicle_id INT NOT NULL,
    category VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    maintenance_date DATE NOT NULL,
    mileage INT NOT NULL,
    cost DECIMAL(10,2) NOT NULL,
    next_due_mileage INT NULL,
    next_due_date DATE NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_maintenance_vehicle
        FOREIGN KEY (vehicle_id) REFERENCES vehicle(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_maintenance_mileage CHECK (mileage >= 0),
    CONSTRAINT chk_maintenance_cost CHECK (cost >= 0),
    CONSTRAINT chk_maintenance_next_mileage CHECK (
        next_due_mileage IS NULL OR next_due_mileage >= 0
    ),
    KEY idx_maintenance_vehicle_date (vehicle_id, maintenance_date),
    KEY idx_maintenance_category (category)
) ENGINE=InnoDB;
