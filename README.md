<<<<<<< HEAD
# Placify (Java console app, JDBC + MySQL)

## Setup
1. Start MySQL, then run `sql/schema.sql` and (optionally) `sql/seed.sql`. They use the database name `placify_console`
   (change it in `sql/*.sql`, `config/db.properties` and the default URL in `src/DBConnection.java` if you want another).
   `seed.sql` is not re-runnable; re-run `schema.sql` first to reset (it drops and recreates the tables).
2. Edit `config/db.properties` with your MySQL username and password.

## Build and run (from this folder)
Windows: `build.bat` then `run.bat`
Linux/macOS: `./build.sh` then `./run.sh`
(Manual: `javac -cp "lib/*" -d out <all .java files under src>` then `java -cp "out:lib/*" ui.Main`; use `;` instead of `:` on Windows.)

## Diagrams
- `docs/er-diagram.png` and `docs/class-diagram.png` (sources: `docs/*.mmd`)

## Demo logins (seed data)
- Student: aisha@example.com / 1234
- Recruiter: neha@google.com / 1234
- Admin: admin@placify.com / admin123 (hard-coded in AdminMenu)

## Folder layout
    Placify/
    |-- src/            source code, one folder per package
    |   |-- model/      User, Student, Recruiter, Job, Application, Company, enums, RankedItem
    |   |-- exception/  IneligibleException, InvalidInputException, JobClosedException, JobNotFoundException
    |   |-- dao/        DBConnection, UserDAO, JobDAO, ApplicationDAO, CompanyDAO, ActivityLogDAO (all SQL)
    |   |-- service/    JobService, JobRepository, JobFactory, JobEligibility, sorters, ApplicationQueue/Task
    |   `-- ui/         Main and the console menus (Student, Recruiter, Admin, Account)
    |-- out/            compiled .class files (created by the build script)
    |-- lib/            MySQL JDBC driver
    |-- config/         db.properties
    |-- sql/            schema.sql, seed.sql
    |-- docs/           ER and class diagrams
    |-- build.sh / build.bat, run.sh / run.bat
    `-- README.md

## Rules worth knowing
- Applying takes one opening; withdrawing or a recruiter rejecting gives it back.
- Only the admin can change a student's CGPA (menu option 13).
- A job that already has applicants can't have its minimum CGPA raised, and deleting it asks for confirmation.
=======
# Placify-Java-Project
>>>>>>> 49ae843ea1a2e46334f4e1e2eb24ed0c6328f636
