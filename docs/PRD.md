# FuelFlow – Product Requirements Document (2-page content)

## 1. Problem in the client's words
“At the end of every shift my staff write the meter readings in a book and I work out the sales and the cash by hand. Sometimes the cash is short and I find out days later. I want the shift closed on a phone, the sales worked out for me, any difference shown at once, and nothing final until I approve it.”

## 2. Users
- **Attendant:** signs in, opens a shift, enters closing meter readings, records cash/UPI/card, reviews calculated totals, submits, and corrects a returned shift.
- **Manager:** signs in, maintains product/nozzle master data and prices, sets the acceptable difference threshold, reviews shifts, approves or returns with a remark, and checks history/audit records.

## 3. Testable must-haves
1. The system authenticates users and enforces MANAGER and ATTENDANT roles.
2. A manager can create and maintain products, nozzles and prices.
3. An attendant can open a shift; opening readings are populated from the last approved nozzle readings and are not user-editable.
4. A closing reading lower than its opening reading is rejected.
5. Litres and sales are calculated by the backend for each nozzle and summed for the shift.
6. Cash, UPI and card are recorded; total collection and difference are calculated by the backend.
7. A shift can be submitted for manager review and cannot be edited while submitted.
8. A manager can approve or return a submitted shift; returning requires a remark.
9. Approved shifts and their readings cannot be changed, including by direct database update.
10. The system records who performed important actions and when.

## 4. Calculation rules
- Litres sold = closing meter − opening meter.
- Sales amount = litres sold × price per litre captured when the shift opened.
- Total sales = sum of nozzle sales.
- Total collection = cash + UPI + card.
- Difference = total sales − total collection.
- Positive difference means shortage; negative means excess; zero means matched.
- Flag when absolute difference exceeds the manager-configured limit.
- Currency calculations use decimal types, not floating-point arithmetic.

## 5. Ten client questions and working assumptions
| Question to ask | Assumption until clarified |
|---|---|
| Can more than one attendant work simultaneously? | Yes, different attendants may have shifts concurrently. |
| Can one attendant have multiple open shifts? | No; one active shift per attendant is intended. |
| Can the same nozzle be used in overlapping shifts? | No; a nozzle must not be assigned to two concurrently open shifts. |
| Are meter readings fractional? | Yes, store to three decimal places. |
| How many decimal places are used for prices? | Three decimal places per litre. |
| What is the acceptable difference limit? | Manager-configured, initial test default ₹100. |
| Can a manager change a price during a shift? | Yes, but existing shift price snapshots remain unchanged. |
| Can an approved shift be reopened? | No; correction requires a separately audited reversal process, not included. |
| Can a returned shift be changed? | Yes, by its original attendant, then resubmitted. |
| Are there multiple stations/branches? | One station in this build; multi-branch support is out of scope. |

## 6. Deliberately not building
Multi-branch tenancy, inventory procurement, GST invoicing, payment-gateway integration, staff payroll, customer loyalty, hardware meter integration, and a native mobile app.

## 7. Acceptance
The product is accepted when the ten test cases in `TEST_SHEET.md` pass against the deployed public link, including role denial, lower-reading refusal, correct reconciliation, approval immutability and return-with-remark.
