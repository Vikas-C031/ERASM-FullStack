-- ERASM | Fresh MySQL 8+ installation. Existing tables and credentials are preserved.

CREATE DATABASE IF NOT EXISTS erasm_db CHARACTER SET utf8mb4;

USE erasm_db;

CREATE TABLE IF NOT EXISTS `roles` (
  `role_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `role_name` enum('ADMIN','AUDITOR','DELIVERY_MANAGER','EMPLOYEE','RESOURCE_MANAGER') NOT NULL,
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `UK716hgxp60ym1lifrdgp67xt5k` (`role_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `employees` (
  `employee_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `department` varchar(100) NOT NULL,
  `designation` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `employee_code` varchar(20) NOT NULL,
  `experience` double NOT NULL,
  `first_name` varchar(50) NOT NULL,
  `joining_date` date NOT NULL,
  `last_name` varchar(50) NOT NULL,
  `phone` varchar(10) NOT NULL,
  `role_id` bigint NOT NULL,
  PRIMARY KEY (`employee_id`),
  UNIQUE KEY `UKj9xgmd0ya5jmus09o0b8pqrpb` (`email`),
  UNIQUE KEY `UKetqhw9qqnad1kyjq3ks1glw8x` (`employee_code`),
  UNIQUE KEY `UKgnponadwwxr5nm2tqe5b905hs` (`phone`),
  KEY `FKah490190ww1q2a4piuv41hk6e` (`role_id`),
  CONSTRAINT `FKah490190ww1q2a4piuv41hk6e` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `users` (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `email` varchar(255) NOT NULL,
  `enabled` bit(1) NOT NULL,
  `password` varchar(255) NOT NULL,
  `username` varchar(50) NOT NULL,
  `employee_id` bigint NOT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  UNIQUE KEY `UKr43af9ap4edm43mmtq01oddj6` (`username`),
  UNIQUE KEY `UKd1s31g1a7ilra77m65xmka3ei` (`employee_id`),
  CONSTRAINT `FK6p2ib82uai0pj9yk1iassppgq` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `skills` (
  `skill_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `category` varchar(50) NOT NULL,
  `skill_name` varchar(100) NOT NULL,
  PRIMARY KEY (`skill_id`),
  UNIQUE KEY `UKqdkr64bxreqdbn6b4k9vumvp3` (`skill_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `employee_skills` (
  `employee_skill_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `skill_level` enum('ADVANCED','BEGINNER','EXPERT','INTERMEDIATE') NOT NULL,
  `years_of_experience` double NOT NULL,
  `employee_id` bigint NOT NULL,
  `skill_id` bigint NOT NULL,
  PRIMARY KEY (`employee_skill_id`),
  UNIQUE KEY `UKfe5ma5xs8n2ekumehtvg4sn1w` (`employee_id`,`skill_id`),
  KEY `FK8anwsnenk9d8nirjuov0ywinb` (`skill_id`),
  CONSTRAINT `FK8anwsnenk9d8nirjuov0ywinb` FOREIGN KEY (`skill_id`) REFERENCES `skills` (`skill_id`),
  CONSTRAINT `FKf1412wfxc2xjq9gbfm6v0op0` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `certifications` (
  `certification_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `certificate_number` varchar(100) DEFAULT NULL,
  `certificate_url` varchar(255) DEFAULT NULL,
  `certification_name` varchar(150) NOT NULL,
  `expiry_date` date DEFAULT NULL,
  `issue_date` date NOT NULL,
  `issuing_organization` varchar(100) NOT NULL,
  `employee_id` bigint NOT NULL,
  PRIMARY KEY (`certification_id`),
  UNIQUE KEY `UK2d1ckh2kion1hs08pluprue1s` (`certificate_number`),
  KEY `FK8jk3p8d9bytcopb1mb9yb3to9` (`employee_id`),
  CONSTRAINT `FK8jk3p8d9bytcopb1mb9yb3to9` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `projects` (
  `project_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `budget` decimal(15,2) NOT NULL,
  `client_name` varchar(100) NOT NULL,
  `end_date` date NOT NULL,
  `project_code` varchar(20) NOT NULL,
  `project_name` varchar(100) NOT NULL,
  `start_date` date NOT NULL,
  `status` enum('ACTIVE','COMPLETED','ON_HOLD','PLANNED') NOT NULL,
  `technology_stack` varchar(500) NOT NULL,
  PRIMARY KEY (`project_id`),
  UNIQUE KEY `UK1batb7mq0elcfcs3d6maqo6sg` (`project_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `resource_requests` (
  `request_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `experience_required` double NOT NULL,
  `number_of_resources` int NOT NULL,
  `priority` enum('CRITICAL','HIGH','LOW','MEDIUM') NOT NULL,
  `request_date` date NOT NULL,
  `requested_role` varchar(100) NOT NULL,
  `status` enum('ALLOCATED','APPROVED','COMPLETED','DRAFT','REJECTED','REVIEW','SUBMITTED') NOT NULL,
  `project_id` bigint NOT NULL,
  `requested_by` bigint NOT NULL,
  `skill_id` bigint NOT NULL,
  PRIMARY KEY (`request_id`),
  KEY `FKtghqmt481tvabqx37bfp8ueoh` (`project_id`),
  KEY `FKhovsc58v8c9ueqb0shb48erss` (`requested_by`),
  KEY `FK6uh2r2dxvk0d56vu02tbusl7p` (`skill_id`),
  CONSTRAINT `FK6uh2r2dxvk0d56vu02tbusl7p` FOREIGN KEY (`skill_id`) REFERENCES `skills` (`skill_id`),
  CONSTRAINT `FKhovsc58v8c9ueqb0shb48erss` FOREIGN KEY (`requested_by`) REFERENCES `employees` (`employee_id`),
  CONSTRAINT `FKtghqmt481tvabqx37bfp8ueoh` FOREIGN KEY (`project_id`) REFERENCES `projects` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `request_skills` (
  `request_id` bigint NOT NULL,
  `people_needed` int NOT NULL,
  `years_required` double NOT NULL,
  `requested_role` varchar(100) NOT NULL,
  `skill_id` bigint NOT NULL,
  UNIQUE KEY `UKkwxkpylm1dytgef76q4wu83d1` (`request_id`,`skill_id`),
  KEY `FK85ou95ucp7iil63dlmv06jmwr` (`skill_id`),
  CONSTRAINT `FK85ou95ucp7iil63dlmv06jmwr` FOREIGN KEY (`skill_id`) REFERENCES `skills` (`skill_id`),
  CONSTRAINT `FKouip42ph012i8rva84emvd405` FOREIGN KEY (`request_id`) REFERENCES `resource_requests` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `allocations` (
  `allocation_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `allocation_percentage` int NOT NULL,
  `end_date` date NOT NULL,
  `project_role` varchar(100) NOT NULL,
  `start_date` date NOT NULL,
  `status` enum('ACTIVE','CANCELLED','COMPLETED') NOT NULL,
  `employee_id` bigint NOT NULL,
  `project_id` bigint NOT NULL,
  `request_id` bigint DEFAULT NULL,
  `skill_id` bigint DEFAULT NULL,
  PRIMARY KEY (`allocation_id`),
  KEY `FKlidedpimhddtisgg66kca1to7` (`employee_id`),
  KEY `FKlgyvi1ifhphug0govaqwnsqyf` (`project_id`),
  KEY `FKh5014c754b3tn6cqoyw3x3qsh` (`request_id`),
  KEY `FKrne35755g7qnjlp9d6cg37ydp` (`skill_id`),
  CONSTRAINT `FKh5014c754b3tn6cqoyw3x3qsh` FOREIGN KEY (`request_id`) REFERENCES `resource_requests` (`request_id`),
  CONSTRAINT `FKlgyvi1ifhphug0govaqwnsqyf` FOREIGN KEY (`project_id`) REFERENCES `projects` (`project_id`),
  CONSTRAINT `FKlidedpimhddtisgg66kca1to7` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`),
  CONSTRAINT `FKrne35755g7qnjlp9d6cg37ydp` FOREIGN KEY (`skill_id`) REFERENCES `skills` (`skill_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `time_entries` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `bench_hours` decimal(4,2) NOT NULL,
  `billable_hours` decimal(4,2) NOT NULL,
  `total_hours` decimal(4,2) NOT NULL,
  `work_date` date NOT NULL,
  `employee_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK8269hcw89bi0em91mx8a3kqcv` (`employee_id`,`work_date`),
  KEY `idx_work_date` (`work_date`),
  CONSTRAINT `FK7ts9hn6i2fjkskn5j79ja6p0v` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `audit_logs` (
  `audit_log_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `action` enum('CREATE','DELETE','LOGIN','LOGOUT','UPDATE') NOT NULL,
  `action_time` datetime(6) NOT NULL,
  `description` varchar(500) NOT NULL,
  `entity_id` bigint NOT NULL,
  `entity_name` varchar(100) NOT NULL,
  `employee_id` bigint NOT NULL,
  PRIMARY KEY (`audit_log_id`),
  KEY `FK6geiy0g1j2se38krkm52jvavh` (`employee_id`),
  CONSTRAINT `FK6geiy0g1j2se38krkm52jvavh` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO roles (role_name,created_at,updated_at) VALUES
  ('ADMIN',NOW(),NOW()),
  ('DELIVERY_MANAGER',NOW(),NOW()),
  ('RESOURCE_MANAGER',NOW(),NOW()),
  ('EMPLOYEE',NOW(),NOW()),
  ('AUDITOR',NOW(),NOW())
ON DUPLICATE KEY UPDATE role_id = role_id;
