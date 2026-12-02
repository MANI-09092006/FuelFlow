# FuelFlow requirement-to-implementation mapping

| Requirement | Implementation | Verification |
|---|---|---|
| Two roles and separate sign-in | `AuthService`, `AuthController`, `SecurityConfig`, React role-aware `Shell` and `Dashboard`; roles `MANAGER` and `ATTENDANT` (Worker). | Register/login both roles; try worker token on manager route (403). |
| Manager-only worker access | Manager generates a station invitation code; worker registration requires that code and stores `app_users.manager_id`. Manager worker API returns only workers linked to that manager. | Create two managers and workers using each code; verify cross-manager isolation. |
| Manager product/nozzle master | `MasterController`, `Product`, `Nozzle`; `manager_id` ownership. A nozzle links to a manager-owned product and has a meter. | Add products and nozzles under two managers; verify each manager sees only their own. |
| Manager shift assignment | `AssignmentController`, `ShiftAssignment`, `shift_assignments`; assignment stores `assigned_by`. | Assign a date/name/start/end time to an owned worker. |
| Worker accept/start | Worker `Assigned shifts` page and `/assignments/{id}/accept`, `/assignments/{id}/start`. Start uses the exact accepted assignment. | Accept then start; verify assignment transitions ASSIGNED → ACCEPTED → STARTED. |
| Opening meter locked | `ShiftService.open` snapshots each manager-owned nozzle's current meter and product price. Frontend displays opening reading without an input. | Inspect `shift_readings`; verify no opening-reading input is present. |
| Closing meter and fuel sales | `ShiftService.saveReadings`; backend rejects closing below opening, calculates litres and amount using captured price. | Test lower-than-opening rejection and calculation precision. |
| Per-nozzle payment ledger | `sales_transactions`; worker selects nozzle, sees its product, selects CASH/UPI/CARD and enters amount. Cash/UPI/Card totals are derived from transactions. | Add/remove a transaction and verify totals and manager review detail. |
| Reconciliation alert | `manager_settings.difference_limit`; `ShiftService.recalculate` calculates sales, collection, difference and flag. | Set different limits for two managers and verify isolation. |
| Manager pending and review | `ManagerController` returns only the manager's submitted shifts. Manager approves or returns with a remark. | Submit shift; approve; return without remark (reject); return with remark. |
| Approved shift locked | PostgreSQL triggers protect approved shifts, readings and sales transactions; service state checks also block edits. | Attempt application and direct SQL updates after approval. |
| Meter continuity / concurrency | One unresolved station shift (OPEN, SUBMITTED, RETURNED) at a time; manager-row lock serializes start operations. Nozzle meter advances only on approval. | Try starting a second shift before first is approved; expect conflict. |
| Audit | `audit_logs` includes actor, manager scope, action, entity, details and timestamp; database trigger makes audit history append-only. | Verify assignment, accept, start, master changes, readings, transactions, submit, review and setting events. |
| Manager dashboard scope | `/api/manager/overview`, `/api/manager/shifts`, `/api/manager/assignments`, `/api/manager/audit`, product/nozzle endpoints all filter by authenticated manager. | Compare results from two manager accounts. |

## Validation status

- Frontend JSX syntax was checked with the TypeScript JSX parser. A full Vite production build could not be run in this environment because npm dependency installation timed out.
- Maven is not installed in this environment, so the Spring Boot compile/test suite was not executed. Run `mvn test` and `mvn spring-boot:run` locally after setting environment variables.
- Apply PostgreSQL migrations in order and complete `docs/TEST_SHEET.md` against your own Supabase project before relying on the application.
- This source archive has not been deployed or independently security-audited. Before public production use, add rate limiting, password reset, database least-privilege grants/RLS as appropriate, backups, monitoring and a security review.
