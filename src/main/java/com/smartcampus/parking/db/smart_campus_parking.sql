CREATE DATABASE IF NOT EXISTS smart_campus_parking;
USE smart_campus_parking;

-- Running this script again resets the database to the sample data below.
-- Reservations is dropped first because it references the other two tables.
DROP TABLE IF EXISTS Reservations;
DROP TABLE IF EXISTS Parking_Spots;
DROP TABLE IF EXISTS Users;

CREATE TABLE Users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    university_id VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('Student', 'Faculty', 'Admin') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE Parking_Spots (
    spot_id INT AUTO_INCREMENT PRIMARY KEY,
    spot_number VARCHAR(20) NOT NULL,
    zone_name VARCHAR(100) NOT NULL,
    status ENUM('Available', 'Occupied', 'Maintenance') DEFAULT 'Available',
    spot_type ENUM('Standard', 'Faculty', 'Accessible') NOT NULL
);

CREATE TABLE Reservations (
    reservation_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    spot_id INT NOT NULL,
    reservation_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('Active', 'Completed', 'Cancelled') NOT NULL,
    FOREIGN KEY (user_id) REFERENCES Users(user_id),
    FOREIGN KEY (spot_id) REFERENCES Parking_Spots(spot_id)
);

-- Sample users (fictional data). All of them use the password: Password123
-- The values below are real BCrypt hashes of "Password123", so these accounts can log in.
INSERT INTO Users (full_name, university_id, email, password_hash, role) VALUES
('Reem Ahmed', '400000001', 'reem.ahmed@university.edu.sa', '$2a$10$SGGz1i0/EZbJ69RbIe6J5eqf0yqF4886N149T/FQR2Cr/.JKCo1bK', 'Student'),
('Dr. Mona Abdullah', '10203040', 'mona.abdullah@university.edu.sa', '$2a$10$qgxVWlFgPtnNO3DasEM2n.4cXvtNtmBuEjpKSlVdDDRViU/YuPaVG', 'Faculty'),
('Khaled Al-Amri', '90807060', 'khaled.alamri@university.edu.sa', '$2a$10$//tKKv5oPePPn.yYYpoLcejGdctxtODLMnYNE43fDpTZ4OpffcCiy', 'Admin'),
('Sara Al-Qahtani', '400000002', 'sara.qahtani@university.edu.sa', '$2a$10$.LGJ6I8/cUEHQvThBF.R2.69cvXHs1E6yaM4GC9B8kbNgzPU29EG2', 'Student'),
('Dr. Fahad Al-Harbi', '10203099', 'fahad.harbi@university.edu.sa', '$2a$10$DIHR9SbhRZfpEHad9d2f9eCwqxFHg3dmzMYX73KIgIJ9NQSaroWnK', 'Faculty');

INSERT INTO Parking_Spots (spot_number, zone_name, status, spot_type) VALUES
('C-01', 'Gate 3 - CS Building', 'Occupied', 'Standard'),
('C-02', 'Gate 3 - CS Building', 'Available', 'Standard'),
('F-01', 'Gate 1 - Faculty Lot', 'Occupied', 'Faculty'),
('F-02', 'Gate 1 - Faculty Lot', 'Available', 'Faculty'),
('A-01', 'Main Entrance - Gate 2', 'Available', 'Accessible'),
('C-03', 'Gate 3 - CS Building', 'Maintenance', 'Standard');

-- Every 'Active' reservation points to a spot whose status is 'Occupied'
INSERT INTO Reservations (user_id, spot_id, status) VALUES
(1, 1, 'Active'),
(2, 3, 'Active'),
(4, 2, 'Completed'),
(1, 2, 'Cancelled'),
(5, 4, 'Completed');
