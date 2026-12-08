# Module 31 – POS Cash Payment & Tender Management

## Scope
Adds cash-only POS sales tied to the authenticated cashier's active Module 30 shift. It records sale amount, cash tendered and change due. Cash sales are included in the shift's expected drawer cash calculation.

## APIs
- `POST /api/pos/cash-sales` – create a cash sale
- `GET /api/pos/cash-sales/{cashSaleId}` – get a cash sale
- `GET /api/pos/cash-sales/shift/{shiftId}` – list cash sales for a shift

## Request example
```json
{
  "transactionReference": "CASH-M31-0001",
  "terminalCode": "POS-PUNE-001",
  "saleAmount": 750.00,
  "amountTendered": 1000.00,
  "currencyCode": "INR"
}
```
Expected change due: `250.00`.

## Rules
- A cashier must have an active merchant mapping and an OPEN shift.
- Terminal and currency must match that shift.
- Tendered amount must be greater than or equal to sale amount.
- Transaction reference is unique.
- A cash sale is not a card authorization and does not create an issuer authorization, hold, customer-account debit, or card ledger entry.
- Expected drawer cash = opening cash + cash-in - cash-out + completed cash sale amounts. `amountTendered` is not added separately because change is already deducted in `saleAmount` (net cash retained).
- Cash refund handling remains in the existing POS refund feature; this module does not yet create cash refunds.

## Installation
Back up Module 30, extract this ZIP, import/refresh Maven in STS4, and check for compile errors. Hibernate should create `pos_cash_sales` with `ddl-auto=update`.

## Postman
Import `postman/Discover_Module31_POS_Cash_Tender.postman_collection.json` and the environment. Set `baseUrl`, `merchantToken`, `terminalCode`, and `shiftId`.
