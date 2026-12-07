# Discover Payment Simulator — POS Module Update

This ZIP updates the existing Vite + React + TypeScript project and replaces the POS Terminal placeholder with a working local demonstration UI.

## Install and run
1. Extract this ZIP.
2. In the `discover-payment-ui` folder, run `npm install`.
3. Run `npm run dev`.
4. Open the local URL shown by Vite and select **POS Terminal**.

## Included POS features
- Demo product catalogue with search and category filters
- Cart quantity controls and removal
- Subtotal, illustrative 18% tax and total calculation
- Simulated card and cash checkout
- Demo approval/decline response and receipt
- Session transaction list and demo refund action
- Cashier shift open/close control

## Important
The POS workflow currently uses local in-browser state and sample products. It is not yet connected to the Spring Boot backend, a real processor, or any card network. The tax rate and products are illustrative. No real payment or refund is performed. API wiring will be added after confirming the backend endpoint contracts.
