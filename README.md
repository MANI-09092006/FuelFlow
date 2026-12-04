<<<<<<< HEAD
# FuelFlow – Fuel Station Operations Management

FuelFlow is a role-based fuel station operations app built with React + Vite, Java 21 + Spring Boot, Spring Security/JWT, and Supabase PostgreSQL.

## Main features

- Two roles: **Station Manager** and **Worker / Attendant**, with separate dashboards and protected routes.
- Manager-owned station data: products, product prices, nozzles, workers, assignments, shifts, settings and audit history are scoped to the signed-in manager. Workers join a station using that Manager's unique invitation code.
- Manager adds products and nozzles, links each nozzle to a product, and assigns a worker/date/shift/time.
- Worker sees assigned shifts, accepts the assignment, starts work and sees their own shift history.
- Opening meter reading is automatically copied from the last manager-approved closing reading and is read-only.
- Worker enters closing readings for each nozzle. Backend calculates litres and sales using the price snapshot captured at shift start.
- Worker records each collection with nozzle, product snapshot, payment method (Cash/UPI/Card) and amount. The system derives payment totals by method.
- System calculates total sales, total collection, difference and whether the difference exceeds the manager's configured threshold.
- Manager sees pending acceptance / accepted / in-progress assignments, reviews submitted shifts and approves or returns them with a remark.
- Approved shifts, readings and transactions are immutable. Nozzle meter advances only when a shift is approved.
- Audit trail records who performed each important action and when.
- One unresolved shift per station is allowed at a time to protect nozzle meter continuity.

## Requirements

- JDK 21
- Maven 3.9+
- Node.js 20+
- Supabase PostgreSQL project

## 1. Database setup

In Supabase, open **SQL Editor** and run the scripts in this order:

1. `database/001_schema.sql`
2. `database/003_shift_assignments.sql`
3. `database/004_shift_workflow.sql`
4. `database/005_manager_scoping_and_sales.sql`

Run `database/002_seed.sql` only after you have registered a Manager and applied migration 005. It inserts sample PETROL/DIESEL products and nozzles for the first manager. Do not run seed data blindly on a live database.

For an existing database that already has 001, 003 and 004 applied, run only `005_manager_scoping_and_sales.sql`. Do not reset or drop your existing database.

**Legacy data note:** migration 005 attaches legacy products/nozzles without an owner to the first Manager it finds. Legacy workers are linked to the manager who first assigned them, otherwise to the first Manager. Review your current test data before running this migration on a multi-manager production database.

## 2. Backend configuration

Copy `backend/.env.example` to `backend/.env` as a local reference. Spring Boot does not automatically load `.env`; set these variables in PowerShell or IntelliJ Run Configuration.

```powershell
$env:DB_URL="jdbc:postgresql://YOUR-SUPABASE-HOST:5432/postgres?sslmode=require"
$env:DB_USERNAME="YOUR_DATABASE_USER"
$env:DB_PASSWORD="YOUR_DATABASE_PASSWORD"
$env:JWT_SECRET="PASTE_A_NEW_RANDOM_SECRET_AT_LEAST_32_BYTES_LONG"
$env:MANAGER_SIGNUP_CODE="YOUR_PRIVATE_MANAGER_INVITE_CODE"
$env:CORS_ORIGINS="http://localhost:5173"
cd backend
mvn spring-boot:run
```

Backend API: `http://localhost:8080`

Use a restricted database account for the application. Never put Supabase database credentials, service-role keys, JWT secrets or manager invitation codes in frontend code or Git.

## 3. Frontend setup

```powershell
cd frontend
Copy-Item .env.example .env
npm install
npm run dev
```

Frontend: `http://localhost:5173`

If the backend runs elsewhere, set `VITE_API_URL` in `frontend/.env`, e.g. `VITE_API_URL=https://your-api.example.com/api`, then restart Vite.

## 4. Create accounts and connect workers

1. Register the Station Manager using the private `MANAGER_SIGNUP_CODE` configured in the backend.
2. Sign in as Manager and copy the **station worker invitation code** shown on the Manager dashboard.
3. Register each Worker / Attendant through **Create account** using that station invitation code. The worker is linked to that manager at registration.
4. A worker registered with one manager's code cannot be viewed or assigned by another manager. Manager-owned products/nozzles and shift information are isolated from other managers.

## 5. Normal workflow

### Manager

1. Open **Products & nozzles**. Add fuel products with price per litre, then add each nozzle and link it to a product.
2. Open **Assign shifts**. Select a worker, date, shift name and start/end time.
3. Review assignment statuses: `ASSIGNED` (awaiting worker acceptance), `ACCEPTED`, `STARTED`, `COMPLETED`.
4. Open **Pending approvals**. Check each nozzle's opening/closing readings, litres, sales and each payment transaction.
5. Approve the shift or return it with a remark. Configure the reconciliation alert threshold under **Reconciliation settings**.
6. Use **Audit trail** to see actor, action, details and timestamp.

### Worker

1. Open **Assigned shifts**, accept a manager-assigned shift, then select **Start work**.
2. Open **My shifts**. Opening meter values are displayed read-only.
3. Enter the closing meter reading for every nozzle and save. Litres and sales are calculated automatically.
4. For each collection, select the nozzle, check the associated product, choose Cash/UPI/Card and enter the amount. The app totals each payment method automatically.
5. Review sales, collection and difference, then submit to the Manager.
6. If returned, read the manager remark, correct the readings/transactions and resubmit.

Only one station shift may remain OPEN, SUBMITTED or RETURNED at a time. The next worker can start after the previous shift is approved, ensuring opening readings always use the last approved closing readings.

## 6. Useful API routes

- `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me`
- `GET /api/products`, `GET /api/nozzles`
- `POST /api/manager/products`, `PUT /api/manager/products/{id}`
- `POST /api/manager/nozzles`, `PUT /api/manager/nozzles/{id}`
- `GET /api/manager/workers`, `POST /api/manager/assignments`, `GET /api/manager/assignments`
- `GET /api/assignments/my`, `POST /api/assignments/{id}/accept`, `POST /api/assignments/{id}/start`
- `GET /api/shifts/my`, `GET /api/shifts/{id}`, `PUT /api/shifts/{id}/readings`
- `POST /api/shifts/{id}/transactions`, `GET /api/shifts/{id}/transactions`, `DELETE /api/shifts/{id}/transactions/{transactionId}`
- `POST /api/shifts/{id}/submit`
- `GET /api/manager/overview`, `GET /api/manager/shifts`, `GET /api/manager/shifts/pending`
- `POST /api/manager/shifts/{id}/approve`, `POST /api/manager/shifts/{id}/return`
- `GET/PUT /api/manager/settings/difference-limit`, `GET /api/manager/audit`

## 7. Validation

Run the end-to-end cases in `docs/TEST_SHEET.md`. Run `mvn test` in `backend` and `npm run build` in `frontend` before deployment. This supplied source archive has not been deployed or independently security-audited; verify all database permissions, backups, business rules and production security controls before real station use.
=======
# FuelFlow
>>>>>>> 71b15f615479723dc0bd1e645478338fd0117a40
