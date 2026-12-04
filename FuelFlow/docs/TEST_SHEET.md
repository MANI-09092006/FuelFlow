# FuelFlow – Ten-case test sheet

Record actual results and evidence after testing the deployed build. The expected column is not a claim that execution has passed.

| # | Steps | Expected result | Actual result |
|---|---|---|---|
| 1 | Sign in with a valid attendant test account. | JWT issued; attendant dashboard opens. | Pending execution |
| 2 | Sign in with a wrong password. | HTTP 401; no token; no session. | Pending execution |
| 3 | Use an attendant token on a manager endpoint. | HTTP 403. | Pending execution |
| 4 | Open a shift as attendant. | Shift opens; opening reading/price snapshots are generated automatically. | Pending execution |
| 5 | Submit a closing reading below opening. | Request rejected; stored reading remains unchanged. | Pending execution |
| 6 | Enter valid readings and calculate litres/sales. | Litres = closing − opening; sales = litres × captured price. | Pending execution |
| 7 | Record multiple transactions with nozzle, product, payment method and amount. | Cash/UPI/Card totals, collection and sales-minus-collection difference are correct to ₹0.01. | Pending execution |
| 8 | Manager approves a submitted shift. | Status becomes APPROVED; nozzle meter advances to approved closing. | Pending execution |
| 9 | Attempt to edit an approved shift through API and direct SQL. | Both attempts rejected by backend/database protection. | Pending execution |
| 10 | Manager returns a submitted shift without remark, then with remark. | Blank remark rejected; nonblank remark returns shift for attendant correction. | Pending execution |

## Additional concurrency/security checks
- Two attendants opening shifts at the same time must not create overlapping active use of one nozzle.
- A user must not read or modify another attendant's shift.
- A returned shift may be corrected and resubmitted; a submitted shift may not be edited.
- Changing a product price must not alter a previously opened shift's price snapshot.
- Audit entries must be append-only and reflect the actual authenticated actor.


## Release 005 – manager ownership and transaction ledger

| # | Steps | Expected result | Actual result |
|---|---|---|---|
| 11 | Create two manager accounts and separate workers/products/nozzles for each. | Each manager sees only their own assigned workers and master data. | Pending execution |
| 12 | Manager A tries to assign a worker already linked to Manager B. | API returns 403; ownership is unchanged. | Pending execution |
| 13 | Assign a shift, accept it as worker and start that exact assignment. | Assignment becomes ACCEPTED then STARTED; shift snapshots only that manager's nozzles. | Pending execution |
| 14 | Enter a payment transaction with nozzle, product, method and amount. | Transaction is stored with actor/time; Cash/UPI/Card totals recalculate. | Pending execution |
| 15 | Manager A requests pending shifts and audit log. | Only Manager A's station rows are returned. | Pending execution |
| 16 | Try to start another station shift while one is OPEN, SUBMITTED or RETURNED. | Start is blocked until review is completed, protecting meter continuity. | Pending execution |
| 17 | Manager returns a shift; worker removes/corrects transaction and resubmits. | Return remark is shown; correction is allowed; resubmission clears previous review metadata. | Pending execution |
