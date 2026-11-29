-- SkillConnect MySQL 8 Initialization Script
-- Run this script once in MySQL 8 if databases are not auto-created on startup.

CREATE DATABASE IF NOT EXISTS skillconnect_course_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS skillconnect_enrollment_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
