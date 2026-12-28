-- create databse
CREATE DATABASE IF NOT EXISTS explore_lanka CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE explore_lanka;

CREATE TABLE IF NOT EXISTS roles (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(255) NOT NULL UNIQUE
);

-- store system roles
CREATE TABLE IF NOT EXISTS users (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(255) NOT NULL,
 email VARCHAR(255) NOT NULL UNIQUE, password VARCHAR(255) NOT NULL
);

-- connect user with roles
CREATE TABLE IF NOT EXISTS user_roles (
 user_id BIGINT NOT NULL, role_id BIGINT NOT NULL, PRIMARY KEY(user_id,role_id),
 FOREIGN KEY(user_id) REFERENCES users(id), FOREIGN KEY(role_id) REFERENCES roles(id)
);

-- store tourism destination
CREATE TABLE IF NOT EXISTS destinations (
 destination_id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(255), location VARCHAR(255),
 description VARCHAR(2000), image_url VARCHAR(500), category VARCHAR(255), availability BIT NOT NULL
);

-- store tour packages
CREATE TABLE IF NOT EXISTS tour_packages (
 package_id BIGINT AUTO_INCREMENT PRIMARY KEY, package_name VARCHAR(255), destination_id BIGINT NOT NULL,
 duration INT NOT NULL, price DECIMAL(38,2), description VARCHAR(2000), image_url VARCHAR(500), availability BIT NOT NULL,
 FOREIGN KEY(destination_id) REFERENCES destinations(destination_id), CHECK(duration>0), CHECK(price>0)
);

-- store booking details
CREATE TABLE IF NOT EXISTS booking_customizations (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, hotel_preference VARCHAR(255), transport_preference VARCHAR(255),
 activities VARCHAR(1000), meal_preference VARCHAR(255)
);

-- store customer bookings
CREATE TABLE IF NOT EXISTS bookings (
 booking_id BIGINT AUTO_INCREMENT PRIMARY KEY, tourist_id BIGINT NOT NULL, package_id BIGINT NOT NULL,
 booking_date DATE NOT NULL, number_of_people INT NOT NULL, status VARCHAR(255), special_requests VARCHAR(2000),
 total_price DECIMAL(14,2), discount_percentage INT NOT NULL DEFAULT 0, customization_id BIGINT UNIQUE, version BIGINT NOT NULL DEFAULT 0,
 FOREIGN KEY(tourist_id) REFERENCES users(id), FOREIGN KEY(package_id) REFERENCES tour_packages(package_id),
 FOREIGN KEY(customization_id) REFERENCES booking_customizations(id),
 CHECK(number_of_people BETWEEN 1 AND 50), CHECK(status IN ('PENDING','APPROVED','REJECTED','CANCELLED','COMPLETED')),
 INDEX idx_bookings_date(booking_date), INDEX idx_bookings_status(status)
);

-- store booking payments
CREATE TABLE IF NOT EXISTS payments (
    payment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    amount DECIMAL(14,2) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    payment_date DATETIME NOT NULL,

	-- connect payment with booking
    FOREIGN KEY (booking_id)
        REFERENCES bookings(booking_id),
	
    -- payment validate
    CHECK (amount > 0),
    CHECK (payment_method IN ('CARD', 'CASH')),
    CHECK (payment_status IN ('PENDING', 'PAID', 'FAILED'))
);

-- store promotional offers
CREATE TABLE IF NOT EXISTS offers (
 offer_id BIGINT AUTO_INCREMENT PRIMARY KEY, title VARCHAR(255), description VARCHAR(2000), discount_percentage INT NOT NULL,
 start_date DATE, end_date DATE, package_id BIGINT NOT NULL,
 FOREIGN KEY(package_id) REFERENCES tour_packages(package_id), CHECK(end_date>=start_date), CHECK(discount_percentage BETWEEN 1 AND 90)
);

-- store customer feedback
CREATE TABLE IF NOT EXISTS feedback (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL, message VARCHAR(2000), rating INT NOT NULL,
 response VARCHAR(2000), created_at DATETIME(6), FOREIGN KEY(user_id) REFERENCES users(id), CHECK(rating BETWEEN 1 AND 5)
);

-- store vehicles
CREATE TABLE IF NOT EXISTS vehicles (
 vehicle_id BIGINT AUTO_INCREMENT PRIMARY KEY, vehicle_number VARCHAR(255) NOT NULL UNIQUE,
 vehicle_type VARCHAR(255), capacity INT NOT NULL, driver_name VARCHAR(255), availability BIT NOT NULL, CHECK(capacity>0)
);

-- store transport schedules
CREATE TABLE IF NOT EXISTS transport_schedules (
 schedule_id BIGINT AUTO_INCREMENT PRIMARY KEY, vehicle_id BIGINT NOT NULL, date DATE,
 pickup_location VARCHAR(255), drop_location VARCHAR(255), FOREIGN KEY(vehicle_id) REFERENCES vehicles(vehicle_id),
 CONSTRAINT uk_vehicle_date UNIQUE(vehicle_id,date)
);

-- store evets
CREATE TABLE IF NOT EXISTS events (
 event_id BIGINT AUTO_INCREMENT PRIMARY KEY, event_name VARCHAR(255), description VARCHAR(2000), location VARCHAR(255),
 date DATE, image_url VARCHAR(500), availability BIT NOT NULL
);

CREATE TABLE IF NOT EXISTS activities (
 activity_id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(255), description VARCHAR(2000),
 price DECIMAL(38,2), duration INT NOT NULL, CHECK(price>=0), CHECK(duration>0)
);

CREATE TABLE IF NOT EXISTS event_registrations (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, event_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
 FOREIGN KEY(event_id) REFERENCES events(event_id), FOREIGN KEY(user_id) REFERENCES users(id),
 CONSTRAINT uk_event_user UNIQUE(event_id,user_id)
);

CREATE TABLE IF NOT EXISTS notifications (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL, message VARCHAR(2000), is_read BIT NOT NULL,
 created_at DATETIME(6), FOREIGN KEY(user_id) REFERENCES users(id), INDEX idx_notification_user_date(user_id,created_at)
);

-- Add default system roles
INSERT IGNORE INTO roles(name) VALUES ('TOURIST'),('TOURISM_OPERATION_MANAGER'),('BOOKING_MANAGER'),('MARKETING_MANAGER'),('TRANSPORT_MANAGER'),('EVENT_MANAGER');
