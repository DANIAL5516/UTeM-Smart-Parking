-- --------------------------------------------------------
-- Host:                         127.0.0.1
-- Server version:               10.4.32-MariaDB - mariadb.org binary distribution
-- Server OS:                    Win64
-- HeidiSQL Version:             12.22.0.7382
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


-- Dumping database structure for utem_smart_parking
CREATE DATABASE IF NOT EXISTS `utem_smart_parking` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;
USE `utem_smart_parking`;

-- Dumping structure for table utem_smart_parking.activity_logs
CREATE TABLE IF NOT EXISTS `activity_logs` (
  `log_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) DEFAULT NULL,
  `activity_type` varchar(50) NOT NULL,
  `description` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`log_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `activity_logs_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table utem_smart_parking.activity_logs: ~0 rows (approximately)
INSERT INTO `activity_logs` (`log_id`, `user_id`, `activity_type`, `description`, `created_at`) VALUES
	(1, 4, 'LOGIN', 'User logged in successfully.', '2026-12-27 08:31:49'),
	(2, 6, 'LOGIN', 'User logged in successfully.', '2026-12-27 08:40:36');

-- Dumping structure for table utem_smart_parking.notifications
CREATE TABLE IF NOT EXISTS `notifications` (
  `notification_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `title` varchar(100) NOT NULL,
  `message` text NOT NULL,
  `is_read` tinyint(1) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`notification_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `notifications_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table utem_smart_parking.notifications: ~0 rows (approximately)

-- Dumping structure for table utem_smart_parking.parking_areas
CREATE TABLE IF NOT EXISTS `parking_areas` (
  `area_id` int(11) NOT NULL AUTO_INCREMENT,
  `area_name` varchar(100) NOT NULL,
  `location_description` varchar(255) DEFAULT NULL,
  `user_category` varchar(20) DEFAULT 'ALL',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `is_deleted` tinyint(1) DEFAULT 0,
  PRIMARY KEY (`area_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table utem_smart_parking.parking_areas: ~3 rows (approximately)
INSERT INTO `parking_areas` (`area_id`, `area_name`, `location_description`, `user_category`, `created_at`, `is_deleted`) VALUES
	(1, 'Student Parking A', 'Main student parking area', 'STUDENT', '2026-12-25 15:48:06', 0),
	(2, 'Staff Parking B', 'Academic staff parking area', 'STAFF', '2026-12-25 15:48:06', 0),
	(3, 'General Parking C', 'General parking area', 'ALL', '2026-12-25 15:48:06', 0),
	(4, 'Test parking area', 'near test building', 'STAFF', '2026-12-25 18:52:10', 1);

-- Dumping structure for table utem_smart_parking.parking_sessions
CREATE TABLE IF NOT EXISTS `parking_sessions` (
  `session_id` int(11) NOT NULL AUTO_INCREMENT,
  `reservation_id` int(11) NOT NULL,
  `check_in_time` datetime DEFAULT NULL,
  `check_out_time` datetime DEFAULT NULL,
  `session_status` varchar(20) DEFAULT 'NOT_STARTED',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`session_id`),
  UNIQUE KEY `reservation_id` (`reservation_id`),
  CONSTRAINT `parking_sessions_ibfk_1` FOREIGN KEY (`reservation_id`) REFERENCES `reservations` (`reservation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table utem_smart_parking.parking_sessions: ~0 rows (approximately)

-- Dumping structure for table utem_smart_parking.parking_slots
CREATE TABLE IF NOT EXISTS `parking_slots` (
  `slot_id` int(11) NOT NULL AUTO_INCREMENT,
  `area_id` int(11) NOT NULL,
  `slot_code` varchar(20) NOT NULL,
  `slot_type` varchar(30) DEFAULT 'NORMAL',
  `slot_status` varchar(20) DEFAULT 'AVAILABLE',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `is_deleted` tinyint(1) DEFAULT 0,
  PRIMARY KEY (`slot_id`),
  UNIQUE KEY `area_id` (`area_id`,`slot_code`),
  CONSTRAINT `parking_slots_ibfk_1` FOREIGN KEY (`area_id`) REFERENCES `parking_areas` (`area_id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table utem_smart_parking.parking_slots: ~15 rows (approximately)
INSERT INTO `parking_slots` (`slot_id`, `area_id`, `slot_code`, `slot_type`, `slot_status`, `created_at`, `is_deleted`) VALUES
	(1, 1, 'A001', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(2, 1, 'A002', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(3, 1, 'A003', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(4, 1, 'A004', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(5, 1, 'A005', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(6, 2, 'B001', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(7, 2, 'B002', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(8, 2, 'B003', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(9, 2, 'B004', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(10, 2, 'B005', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(11, 3, 'C001', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(12, 3, 'C002', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(13, 3, 'C003', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(14, 3, 'C004', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(15, 3, 'C005', 'NORMAL', 'AVAILABLE', '2026-12-25 15:48:14', 0),
	(16, 3, 'C006', 'MOTORCYCLE', 'AVAILABLE', '2026-12-25 18:37:36', 1);

-- Dumping structure for table utem_smart_parking.reservations
CREATE TABLE IF NOT EXISTS `reservations` (
  `reservation_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `vehicle_id` int(11) NOT NULL,
  `slot_id` int(11) NOT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `reservation_status` varchar(20) DEFAULT 'PENDING',
  `qr_code` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `is_deleted` tinyint(1) DEFAULT 0,
  PRIMARY KEY (`reservation_id`),
  KEY `user_id` (`user_id`),
  KEY `vehicle_id` (`vehicle_id`),
  KEY `slot_id` (`slot_id`),
  CONSTRAINT `reservations_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `reservations_ibfk_2` FOREIGN KEY (`vehicle_id`) REFERENCES `vehicles` (`vehicle_id`),
  CONSTRAINT `reservations_ibfk_3` FOREIGN KEY (`slot_id`) REFERENCES `parking_slots` (`slot_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table utem_smart_parking.reservations: ~0 rows (approximately)
INSERT INTO `reservations` (`reservation_id`, `user_id`, `vehicle_id`, `slot_id`, `start_time`, `end_time`, `reservation_status`, `qr_code`, `created_at`, `is_deleted`) VALUES
	(1, 6, 5, 1, '2027-01-01 09:00:00', '2027-01-01 10:00:00', 'CANCELLED', NULL, '2026-12-25 20:32:27', 0),
	(2, 6, 5, 1, '2027-01-15 09:00:00', '2027-01-15 11:00:00', 'CANCELLED', NULL, '2026-12-25 20:50:44', 0),
	(3, 6, 5, 1, '2027-01-15 09:00:00', '2027-01-15 11:00:00', 'CONFIRMED', NULL, '2026-12-25 20:58:11', 0);

-- Dumping structure for table utem_smart_parking.users
CREATE TABLE IF NOT EXISTS `users` (
  `user_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_identifier` varchar(30) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` varchar(20) NOT NULL DEFAULT 'STUDENT',
  `account_status` varchar(20) NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `is_deleted` tinyint(1) DEFAULT 0,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `user_identifier` (`user_identifier`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table utem_smart_parking.users: ~4 rows (approximately)
INSERT INTO `users` (`user_id`, `user_identifier`, `full_name`, `email`, `password_hash`, `role`, `account_status`, `created_at`, `updated_at`, `is_deleted`) VALUES
	(1, 'B012610001', 'Ahmad Hakimi', 'ahmad.student@utem.edu.my', 'TEMP_HASH_001', 'STUDENT', 'ACTIVE', '2026-12-25 15:46:43', '2026-12-25 15:46:43', 0),
	(2, 'B012610002', 'Nur Aisyah', 'aisyah.student@utem.edu.my', 'TEMP_HASH_002', 'STUDENT', 'ACTIVE', '2026-12-25 15:46:43', '2026-12-25 15:46:43', 0),
	(3, 'S01260001', 'Muhammad Staff', 'staff@utem.edu.my', 'TEMP_HASH_003', 'STAFF', 'ACTIVE', '2026-12-25 15:46:43', '2026-12-25 15:46:43', 0),
	(4, 'ADMIN001', 'System Administrator', 'admin@utem.edu.my', '$2a$12$yZNcUcAGHFB4d.PkhvPDau5oo3iI3EKQ2e4oR5XHcmrG.0GId7AgS', 'ADMIN', 'ACTIVE', '2026-12-25 15:46:43', '2026-12-25 18:33:55', 0),
	(5, 'B012699999', 'Test Student', 'teststudent@example.com', '$2a$12$6h3VFYBLGdEKxjiSui6IFOj.KHtea/tWbmKGjmd90XOXPCe1DoFtq', 'STUDENT', 'ACTIVE', '2026-12-25 17:34:10', '2026-12-25 17:34:10', 0),
	(6, 'b032510233', 'danial taib', 'danial@gmial.com', '$2a$12$f9QIope5V2xsgKlNn2Zid..uZKgdYp3SWsYuZxa7hAP8v8Tt112g.', 'STUDENT', 'ACTIVE', '2026-12-25 17:54:39', '2026-12-25 17:54:39', 0),
	(8, 'b000000000', 'Sir Safwan', 'safwan@gmail.com', '$2a$12$dwFIDfas9Y3yaExUr65AEO1z6DoW.szLtHfWLpEVB6vsMKwiDqdoe', 'STAFF', 'ACTIVE', '2026-12-27 08:33:17', '2026-12-27 08:33:17', 0);

-- Dumping structure for table utem_smart_parking.vehicles
CREATE TABLE IF NOT EXISTS `vehicles` (
  `vehicle_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `plate_number` varchar(20) NOT NULL,
  `vehicle_type` varchar(30) NOT NULL,
  `vehicle_brand` varchar(50) DEFAULT NULL,
  `vehicle_color` varchar(30) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `is_deleted` tinyint(1) DEFAULT 0,
  PRIMARY KEY (`vehicle_id`),
  UNIQUE KEY `plate_number` (`plate_number`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `vehicles_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dumping data for table utem_smart_parking.vehicles: ~4 rows (approximately)
INSERT INTO `vehicles` (`vehicle_id`, `user_id`, `plate_number`, `vehicle_type`, `vehicle_brand`, `vehicle_color`, `created_at`, `is_deleted`) VALUES
	(1, 1, 'JWA1234', 'CAR', 'Honda', 'White', '2026-12-25 15:46:50', 0),
	(2, 1, 'JWB5678', 'MOTORCYCLE', 'Yamaha', 'Black', '2026-12-25 15:46:50', 0),
	(3, 2, 'JWC9012', 'CAR', 'Perodua', 'Silver', '2026-12-25 15:46:50', 0),
	(4, 3, 'JWD3456', 'CAR', 'Toyota', 'Blue', '2026-12-25 15:46:50', 0),
	(5, 6, 'JGL7584', 'CAR', 'PROTON', 'BLUE', '2026-12-25 20:28:27', 0);

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
