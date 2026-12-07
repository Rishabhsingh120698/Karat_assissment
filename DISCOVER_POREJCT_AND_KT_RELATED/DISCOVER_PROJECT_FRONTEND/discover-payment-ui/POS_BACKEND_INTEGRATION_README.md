# Discover Payment UI — POS Backend Integration

## What this build connects
- `POST /api/auth/login` — merchant/admin login
- `GET /api/auth/me` — restores the signed-in user
- `GET /api/pos/shifts/active` — loads the active shift
- `GET /api/pos/transactions` — loads merchant card-payment history
- `POST /api/pos/transactions` — creates a card authorization
- `POST /api/pos/transactions/{id}/capture` — captures an AUTHORIZED payment
- `POST /api/pos/cash-sales` — records a cash sale
- Refund API functions are defined in `src/services/posApi.ts`; refund UI is not yet enabled in this first integration pass.

## Important source-backed constraints
- Card payment request requires `transactionReference`, `terminalCode`, `cardToken`, `amount`, `currencyCode`.
- Cash sale request requires `transactionReference`, `terminalCode`, `saleAmount`, `amountTendered`, `currencyCode`.
- Cash sale requires an OPEN shift matching the terminal and currency.
- Card payment requires an active merchant mapping, active merchant/store/terminal and a valid simulator `cardToken`.
- The catalogue and 18% tax remain sample frontend data. Confirm actual product/tax configuration before treating the totals as business-authoritative.
- The UI deliberately does not convert the old card last-four display field into a fake card token. Use a valid token from your backend test data.

## Install
1. Back up your current `discover-payment-ui` folder.
2. Extract this ZIP and copy its `discover-payment-ui` contents over the existing project. Do not copy old `node_modules`.
3. Run `npm install`.
4. Ensure Spring Boot is running on port 8080.
5. Run `npm run dev`.
6. Open the POS Terminal, sign in with the existing MERCHANT account, and verify the active shift appears.
7. Test cash sale first with a small amount. Then test card authorization using a valid backend simulator card token.

## CORS
If the browser reports a CORS error, configure your existing Spring Security/CORS setup to allow the Vite origin (usually `http://localhost:5173`) for the required methods and Authorization/Content-Type headers. Do not disable security globally.

## Notes
- JWT is kept in `sessionStorage` for this browser tab and removed on sign-out.
- This is an educational local simulator. No live card network or real money movement is implied.
- The integration source is based on the backend controllers and DTOs supplied in `discover-authorization(8).zip`. Runtime testing against your local database is still required.
