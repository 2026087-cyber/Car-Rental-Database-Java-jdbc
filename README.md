# Car Rental Database Management & Java JDBC Application

Academic project developed for the **Databases** and **Introduction to Programming** modules at CCT College Dublin. The project covers the complete lifecycle of a relational database: from normalization (1NF to 3NF) and Entity-Relationship modelling (Chen notation) to MySQL implementation and a Java console application connected via JDBC.

## Repository Structure
- `docs/`: Academic report (Normalization, ER diagram, SQL implementation, Reverse Engineering).
- `src/`: Java source code (`AssignmentProgrammingDB.java`).
- `sql/`: SQL scripts for database creation, table definitions, and sample data insertion.

## Tech Stack
- **Database:** MySQL (InnoDB, Foreign Keys, Referential Integrity).
- **Modelling:** Chen Notation ERD, Crow's Foot EER Diagram (via MySQL Workbench Reverse Engineering).
- **Backend:** Java (JDBC, `PreparedStatement`, `ResultSet`).

## Database Design & Normalization
The starting point was an unnormalized car rental dataset. The design was normalized step-by-step:
1. **1NF:** Eliminated repeating groups (services separated into atomic rows) and defined a composite primary key.
2. **2NF:** Removed partial dependencies by decomposing into `CarRental`, `Customer`, `ServiceDetail`, and `ServiceBooking`.
3. **3NF:** Removed transitive dependencies by extracting `BaseRent` into a separate `CarDetail` table linked by `CarType`.

## Final Schema (3NF)
- **Customer:** `CustID (PK)`, Name, DOB, Age, CustAddress.
- **CarDetail:** `CarType (PK)`, BaseRent.
- **ServiceDetail:** `ServiceName (PK)`, ServiceCharge.
- **CarRental:** `BookingID (PK)`, CarType (FK), CustID (FK), DateBooking.
- **ServiceBooking:** `BookingID (PK, FK)`, ServiceName (PK, FK) — junction table resolving N:N relationship.

## Java Application Features
The Java console application connects to the MySQL database and provides an 8-option menu:
1. Search cars rented by a client.
2. Total rental income by car type.
3. Clients with a minimum number of bookings.
4. Clients without bookings.
5. Total income by additional service.
6. Update base price of a car type.
7. Total bookings by year.
8. Exit.

Includes input validation (regex checks, loop control), `PreparedStatement` to prevent SQL injection, and proper SQL exception handling.

## How to Run
1. Import the SQL script into MySQL (database name: `assignment_db`).
2. Update the database credentials in `AssignmentProgrammingDB.java`.
3. Compile and run the Java application.
