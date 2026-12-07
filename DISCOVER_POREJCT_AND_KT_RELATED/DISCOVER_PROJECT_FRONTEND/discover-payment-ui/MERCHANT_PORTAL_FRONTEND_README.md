# Merchant Portal frontend integration

This build preserves the existing POS Terminal implementation and adds a backend-connected Merchant Portal.

## Backend endpoints used
- `POST /api/auth/login` and `GET /api/auth/me`
- `GET /api/merchant-portal/dashboard`
- `GET /api/merchant-portal/profile`
- `GET /api/merchant-portal/stores`
- `GET /api/merchant-portal/terminals`
- `GET /api/merchant-portal/transactions?page=0&size=20`
- `GET /api/merchant-portal/refunds?page=0&size=20`
- `GET /api/merchant-portal/settlements`
- `GET /api/merchant-portal/statements/transactions.csv`

The portal uses the existing shared Axios client and JWT session token from `src/services/posApi.ts`.
It does not send a merchant ID; the backend must resolve the merchant from the authenticated username.

## Install/run
1. Back up the current project folder.
2. Extract this ZIP and copy the `discover-payment-ui` folder contents over the existing project, preserving your `.env` if you have one.
3. Do not copy `node_modules`.
4. Run `npm install`.
5. Ensure Spring Boot is running on `http://localhost:8080` and CORS permits `http://localhost:5173`.
6. Run `npm run dev`.
7. Open Merchant Portal and sign in as `merchant01` with its existing backend password.

## Notes
- Dashboard summary fields are rendered defensively because the UI should reflect the exact DTO returned by the running backend.
- Transaction and refund results support either a JSON array or a Spring Page-style `content` array.
- CSV export uses the authenticated backend endpoint.
- Runtime API response compatibility must be verified against the user's running backend.
