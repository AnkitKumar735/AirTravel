-- Migration: Create core flight domain tables (aircraft, routes, crew, flights, flight_crew_assignment)
-- Version: 1.2 (follows existing V1_1__Create_manufacturer_seat_configs_table.sql)
-- Note: Generated from JPA entities Aircraft, Route, Crew, Flight (including join table)
-- Database: MySQL 8+

-- =========================
-- TABLE: aircraft
-- =========================
CREATE TABLE aircraft (
    aircraft_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    aircraft_number VARCHAR(255) NOT NULL UNIQUE,
    manufacturer VARCHAR(255) NOT NULL,
    model VARCHAR(255) NOT NULL,
    capacity INT NOT NULL,
    economy_seats INT NULL,
    business_seats INT NULL,
    first_class_seats INT NULL,
    aircraft_code VARCHAR(255) UNIQUE,
    seat_configuration_locked TINYINT(1) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'INACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_aircraft_number (aircraft_number),
    INDEX idx_aircraft_status (status)
);

-- =========================
-- TABLE: routes
-- =========================
CREATE TABLE routes (
    route_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_code VARCHAR(255) NOT NULL UNIQUE,
    origin_city VARCHAR(255) NOT NULL,
    destination_city VARCHAR(255) NOT NULL,
    origin_airport VARCHAR(255) NOT NULL,
    destination_airport VARCHAR(255) NOT NULL,
    distance_km INT NULL,
    estimated_duration_minutes INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_route_code (route_code),
    INDEX idx_route_origin_dest (origin_city, destination_city)
);

-- =========================
-- TABLE: crew
-- =========================
CREATE TABLE crew (
    crew_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    crew_code VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    position VARCHAR(30) NOT NULL,
    status VARCHAR(30) DEFAULT 'AVAILABLE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_crew_code (crew_code),
    INDEX idx_crew_status (status),
    INDEX idx_crew_position (position)
);

-- =========================
-- TABLE: flights
-- =========================
CREATE TABLE flights (
    flight_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    flight_number VARCHAR(255) NOT NULL,
    aircraft_id BIGINT NULL,
    route_id BIGINT NULL,
    origin_city VARCHAR(255) NOT NULL,
    destination_city VARCHAR(255) NOT NULL,
    departure_time DATETIME(6) NOT NULL,
    arrival_time DATETIME(6) NOT NULL,
    economy_price DECIMAL(10,2) NOT NULL,
    business_price DECIMAL(10,2) NOT NULL,
    first_class_price DECIMAL(10,2) NOT NULL,
    economy_seats INT NOT NULL,
    business_seats INT NOT NULL,
    first_class_seats INT NOT NULL,
    available_economy_seats INT NOT NULL,
    available_business_seats INT NOT NULL,
    available_first_class_seats INT NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'SCHEDULED',
    created_by BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    original_departure_time DATETIME(6) NULL,
    delay_minutes INT NULL,

    CONSTRAINT uk_flight_number UNIQUE (flight_number),
    CONSTRAINT fk_flights_aircraft FOREIGN KEY (aircraft_id) REFERENCES aircraft(aircraft_id),
    CONSTRAINT fk_flights_route FOREIGN KEY (route_id) REFERENCES routes(route_id),

    INDEX idx_flight_status (status),
    INDEX idx_flight_search (origin_city, destination_city, departure_time, status),
    INDEX idx_flight_departure (departure_time),
    INDEX idx_flight_route (route_id),
    INDEX idx_flight_aircraft (aircraft_id)
);

-- =========================
-- TABLE: flight_crew_assignment (join table for flights <-> crew)
-- =========================
CREATE TABLE flight_crew_assignment (
    flight_id BIGINT NOT NULL,
    crew_id BIGINT NOT NULL,
    PRIMARY KEY (flight_id, crew_id),
    CONSTRAINT fk_fca_flight FOREIGN KEY (flight_id) REFERENCES flights(flight_id) ON DELETE CASCADE,
    CONSTRAINT fk_fca_crew FOREIGN KEY (crew_id) REFERENCES crew(crew_id) ON DELETE CASCADE,

    INDEX idx_fca_crew (crew_id)
);

-- =========================
-- NOTES:
-- 1. ENUMs stored as VARCHAR for portability (status, position).
-- 2. Foreign keys included; remove if cross-service decoupling is desired.
-- 3. manufacturer_seat_configs table created previously in V1_1 migration.
-- 4. CHECK constraints intentionally omitted for broader MySQL version compatibility.
-- End of V1_2__Create_core_flight_domain_tables.sql

