# Module 30 – POS Shift & Cash Drawer Management

## Included source package
`com.discover.authorization.pos.shift`

- `entity/PosShift.java`
- `entity/PosCashMovement.java`
- `repository/PosShiftRepository.java`
- `repository/PosCashMovementRepository.java`
- `dto/OpenPosShiftRequest.java`
- `dto/CashMovementRequest.java`
- `dto/ClosePosShiftRequest.java`
- `dto/PosShiftResponse.java`
- `service/PosShiftService.java`
- `controller/PosShiftController.java`

Hibernate `ddl-auto=update` creates `pos_shifts` and `pos_cash_movements` tables.

## APIs

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/pos/shifts/open` | Open a shift for the authenticated merchant cashier and terminal |
| GET | `/api/pos/shifts/active` | Get the cashier's active shift |
| GET | `/api/pos/shifts/{shiftId}` | Get an owned shift |
| POST | `/api/pos/shifts/{shiftId}/cash-movements` | Record CASH_IN or CASH_OUT |
| POST | `/api/pos/shifts/{shiftId}/close` | Declare counted cash and close shift |
| GET | `/api/pos/shifts/history` | Current cashier's shift history |
| GET | `/api/pos/shifts/{shiftId}/reconciliation` | Reconciliation totals and variance |

## Reconciliation formula

`expectedClosingCash = openingCash + totalCashIn - totalCashOut`

`cashVariance = declaredClosingCash - expectedClosingCash`

A positive variance means excess cash; a negative variance means a shortage.

## Important scope boundary

The existing POS purchase request in this project is card-token based; it does not record a tender type or cash sale. Therefore Module 30 deliberately does **not** count card authorizations as drawer cash or silently treat them as cash sales. Cash drawer events are explicitly entered as CASH_IN / CASH_OUT. A later cash-tender module can add cash sale records and link them to POS transactions.

This module does not move bank/account balances, create payment ledger entries, or process card refunds. It tracks physical cash declared for a cashier's shift.

## Install and test

1. Back up the current Module 29 project.
2. Extract this ZIP and import/open `discover-authorization` in STS4.
3. Refresh Maven and let Hibernate update the schema on application startup.
4. Import the Module 30 Postman collection and environment; select the environment.
5. Set `merchantToken` to a fresh JWT for an active merchant-mapped user.
6. Open a shift for `POS-PUNE-001` (or another active terminal owned by that merchant).
7. Copy returned `shiftId` into the environment variable `shiftId`.
8. Record cash-in and cash-out movements; inspect the expected cash.
9. Close the shift with the counted cash; retrieve reconciliation and history.

The API enforces merchant mapping, terminal ownership, cashier ownership of shifts, and one open shift per cashier-terminal pair. Compile and test in STS4; compilation has not been independently verified in this packaging environment.
