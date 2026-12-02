# FuelFlow – Blueprint and Data Model (one-page content)

## Screen and data flow
```text
ATTENDANT (authenticated)                 MANAGER (authenticated)
  Login                                      Login
    |                                          |
  Dashboard                                 Dashboard
    |                                          |
  Open Shift -> Opening snapshot             Products / Nozzles / Price
    |                                          |
  Closing Readings -> Payments                 Pending Shift Review
    |                                          |
  Calculated Reconciliation <---------------- Review totals
    |                                          |
  Submit ----------------------------------> Approve OR Return + remark
    |                                          |
  My Shift History                         Shift History / Audit
                    |
             Spring Boot API
          JWT + role authorization
                    |
             PostgreSQL (Supabase)
      constraints + triggers + restricted DB role
```

## Tables and relationships
- `app_users(id PK, email UNIQUE, full_name, password_hash, role, active, created_at)`
- `products(id PK, name UNIQUE, current_price, active)`
- `nozzles(id PK, code UNIQUE, product_id FK, current_meter, active)`
- `shifts(id PK, attendant_id FK, status, cash_amount, upi_amount, card_amount, total_sales, total_collection, difference, flagged, opened_at, submitted_at, reviewed_at, reviewed_by FK, manager_remark)`
- `shift_readings(id PK, shift_id FK, nozzle_id FK, opening_reading, closing_reading, price_per_litre, litres_sold, sales_amount, UNIQUE(shift_id,nozzle_id))`
- `station_settings(id PK, difference_limit, updated_at)`
- `audit_logs(id PK, actor_id FK, action, entity_type, entity_id, details, created_at)`

## Key rules
- Shift and reading IDs use PostgreSQL identity sequences, preventing duplicate primary keys.
- One reading per nozzle per shift is enforced by a unique constraint.
- The opening meter is copied from the nozzle's last approved meter at shift opening.
- Price is copied into `shift_readings.price_per_litre`, preserving historical calculations.
- Approved shift and reading update/delete operations are blocked by database triggers.
- Spring Security enforces role access; production deployment must also restrict the database login and apply database-level authorization. Never rely on hidden UI controls.
- Public/anonymous database access is not enabled. The React app talks only to the Spring API.


## Release 005 ownership and payment ledger
- `app_users.manager_id` links each Worker to exactly one Manager; `worker_invite_code` is generated for every Manager and is required during Worker registration.
- `products.manager_id`, `nozzles.manager_id`, `shifts.manager_id` and `audit_logs.manager_id` scope station data to the owning Manager.
- `manager_settings(manager_id, difference_limit)` stores a separate reconciliation threshold per Manager.
- `sales_transactions(shift_id, nozzle_id, product_name_snapshot, payment_method, amount, recorded_by, created_at)` records each collection against a nozzle and payment method.
- Manager APIs filter all worker/assignment/shift/master/settings/audit data by the authenticated Manager.
