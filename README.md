# UTeM SportHub

Smart Sports Facility Booking System

BITP3113 - Object-Oriented Programming

## Project Overview

UTeM SportHub is a Java desktop application designed
to simplify sports facility reservations for students
and facility management for administrators.

## Main Features

### Student
- Account registration and login
- Search available sports facilities
- Book and cancel reservations
- View booking history
- Smart slot recommendations
- Schedule clash prevention

### Administrator
- Manage sports facilities
- Manage time slots
- Manage student accounts
- Manage bookings
- Booking analytics and data visualization

## Technologies

- Java 17 or newer
- Java Swing
- MySQL
- JDBC (MySQL Connector/J)
- JFreeChart
- MVC Architecture
- Eclipse IDE

## Database

The system uses five database tables:

- ADMIN
- STUDENT
- FACILITY
- TIME_SLOT
- BOOKING

The system supports 11 types of sports and
26 sports facilities.

## Innovative Feature

The Smart Slot Recommendation module suggests
alternative available time slots when a selected
slot is unavailable or conflicts with an existing
student reservation.

## Installation

1. Install Java, Eclipse IDE and MySQL.
2. Clone or download this repository.
3. Import the project using Existing Maven Projects.
4. Create a database named utem_sporthub_db.
5. Select the database and import schema.sql.
6. Create a MySQL user named sporthub_app with
   SELECT, INSERT and UPDATE permissions.
7. Configure SPORTHUB_DB_PASSWORD in Eclipse
   Run Configurations under the Environment tab.
8. Run Main.java.

The application automatically creates demonstration
accounts, facilities and initial time slots when
started with an empty database.

## Security

Passwords are hashed using PBKDF2.
Database credentials are not stored in this repository.

Demo accounts are intended for local testing only.

## Academic Project

Developed for BITP3113 Object-Oriented Programming
at Universiti Teknikal Malaysia Melaka (UTeM).
