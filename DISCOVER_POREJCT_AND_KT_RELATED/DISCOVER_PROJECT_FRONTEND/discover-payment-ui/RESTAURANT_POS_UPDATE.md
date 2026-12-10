# Restaurant POS first milestone

## What changed
- POS now loads the authenticated merchant profile from `GET /api/merchant-portal/profile`.
- Merchant MCC `5812` selects a restaurant sample menu; other MCCs retain the existing hardware catalogue for now.
- Restaurant menu includes food/drink cards, categories, search, images, prices, and the existing cart controls.
- Existing shift, card authorization, cash-sale, receipt, transaction-history, and refund workflows remain wired to the existing POS API.
- Restaurant menu data is currently frontend sample data. It is not persisted in the backend yet.

## Run
1. Extract the project.
2. In `discover-payment-ui`, run `npm install`.
3. Run `npm run dev`.
4. Sign in as `merchant02`.

The profile request is authenticated and uses the merchant mapping; no merchant username or merchant ID is hardcoded to select the restaurant catalogue.

## Important limitations
- The restaurant menu is sample frontend data; next milestone is a backend product catalogue API and database persistence.
- The existing 18% tax calculation remains a clearly labelled demo value. Configure actual tax rules before any real-world use.
- Food images are loaded from Unsplash URLs and therefore require internet access.
- Build verification has not been run in this environment because frontend dependencies are not installed here.
