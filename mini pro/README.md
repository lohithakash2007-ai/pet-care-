# PawCare

PawCare is a locally hosted Spring Boot, JDBC, MySQL, HTML, CSS, and JavaScript pet-care management application.

## Requirements

- Java 17 or newer
- Maven 3.8 or newer
- MySQL 8
- VS Code
- MySQL Workbench or a MySQL command-line client

## Database setup

1. Start MySQL.
2. In MySQL, run `database/pawcare.sql`.
3. Create a dedicated database user, or use the local MySQL `root` account only for development.

PowerShell example:

```powershell
mysql -u root -p < database/pawcare.sql
```

Set database environment variables before starting the backend:

```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="3306"
$env:DB_NAME="pawcare_db"
$env:DB_USER="root"
$env:DB_PASSWORD="your_password"
```

`DB_PASSWORD` is intentionally not stored in source code. If no variables are set, the application defaults to `localhost:3306`, database `pawcare_db`, and MySQL user `root` with an empty password.

## Authentication

Register a new account from `http://localhost:8080/register.html`. Passwords are stored using BCrypt, and the Spring session cookie is used for subsequent authenticated API calls. The SQL script includes no usable fake-account credentials.

## Demo account

Use these credentials after registering them through the registration page or when they have been created locally:

- Email: `demo@pawcare.local`
- Password: `Demo@12345`

## Build and run

```powershell
cd "C:\Users\Lohith\OneDrive\Desktop\mini pro"
mvn clean package
java -jar target\pawcare-1.0.0.jar
```

Open `http://localhost:8080`. Set `PORT` to use another port:

```powershell
$env:PORT="9090"
```

In VS Code, install Extension Pack for Java and open this project as a Maven folder. Maven dependencies will be restored automatically. Run the `PawCare` launch task or execute `Main.main()`.

The frontend is served by `ApiServer.java` from `src/main/resources/static`. The frontend calls the same-origin REST endpoints through `fetch()`, so no separate frontend server or CORS setup is needed.

## PriorityQueue

`ReminderQueue` contains a `java.util.PriorityQueue<Reminder>`. Its comparator:

1. Compares `URGENT`, `HIGH`, `MEDIUM`, and `LOW` by ordinal order.
2. Uses the scheduled date/time for reminders with equal priority.
3. Uses the reminder ID as a final deterministic tie-breaker.

`ReminderDAO.loadQueue()` loads active reminders from MySQL into the queue. The API's reminder list is produced from this queue, not JavaScript sorting. `addReminder`, `getNextReminder`, `displayReminders`, `removeReminder`, and `updateReminderPriority` are implemented in `ReminderQueue`.

## AI assistant

Set an API key only in the server environment:

```powershell
$env:PAWCARE_AI_API_KEY="your_key"
```

Never place this key in `script.js` or HTML. The configured UI currently returns a safe server-side fallback and clearly explains that an external provider call must be added. PawCare's assistant fallback does not diagnose conditions and recommends a qualified veterinarian for health concerns.

## API overview

- `GET/POST /api/pets`
- `GET/PUT/DELETE /api/pets/{id}`
- `GET/POST /api/reminders`
- `GET/POST/PUT/DELETE /api/appointments`
- `GET/POST/PUT/DELETE /api/feeding`
- `GET/POST/PUT/DELETE /api/medical`
- `GET/POST/PUT/DELETE /api/health`
- `GET/POST/PUT/DELETE /api/grooming`
- `GET/POST/PUT/DELETE /api/inventory`
- `GET/POST/PUT/DELETE /api/expenses`
- `GET/POST/PUT/DELETE /api/checklist`
- `GET/POST/PUT/DELETE /api/notifications`
- `GET /api/dashboard`
- `POST /api/ai/chat`

POST/PUT bodies use JSON field names matching the database columns.

## Troubleshooting

## Validation performed

- Maven package and test commands completed successfully.
- PriorityQueue JUnit tests passed.
- Spring Boot started successfully on port 8080.
- `http://localhost:8080/` and `/login.html` returned HTTP 200.
- `/api/dashboard` returned HTTP 401 when unauthenticated.
- Database and MySQL CRUD checks require MySQL Server and `database/pawcare.sql` in the local environment.

### Java or Maven is not recognized

Install JDK 17 and Maven, then add their `bin` directories to `PATH`. Restart VS Code after changing environment variables.

### `Communications link failure`

- Confirm MySQL is running.
- Confirm `DB_HOST` and `DB_PORT`.
- Confirm the JDBC user can connect.
- Verify MySQL Connector is downloaded by Maven.

### `Unknown database 'pawcare_db'`

Run `pawcare.sql` first. It creates the database and all required tables.

### `Access denied`

Check `DB_USER` and `DB_PASSWORD`, or create a development user:

```sql
CREATE USER 'pawcare'@'localhost' IDENTIFIED BY 'strong_password';
GRANT ALL PRIVILEGES ON pawcare_db.* TO 'pawcare'@'localhost';
FLUSH PRIVILEGES;
```

Then set `DB_USER=pawcare` and `DB_PASSWORD=strong_password`.

### Port already in use

Set `PORT=9090` before starting the application.

### Frontend cannot load

Open the application through `http://localhost:8080`, not by opening `index.html` directly. Confirm `Main.main()` is running.
