# Discover Pay Studio — Responsive Layout & Role Separation Update

## Changes included

### 1. Responsive layout correction
- Removed the duplicate left margin from the main content area. The permanent Material UI Drawer already occupies its own 264px flex column; applying another 264px margin shifted the workspace twice.
- Reworked the workspace summary metrics into a responsive CSS grid.
- Added minimum-width safeguards to the workspace, panels, tabs, tables, and JSON response areas.
- Made tab navigation horizontally scrollable on narrower screens.
- Added tablet and mobile layout adjustments.

### 2. Role-aware navigation
The sidebar now reads the signed-in role from `sessionStorage` and refreshes when the application dispatches `discover-auth-changed`.

- `MERCHANT`: Overview, POS Terminal, Merchant Portal.
- `ADMIN`: all workspaces.
- `OPERATIONS`: Overview and Admin & Operations. The Users tab is hidden for this role.
- Not signed in: Overview, POS Terminal, Merchant Portal (the latter two contain their own sign-in screens).

### 3. Route protection
- Acquirer & Gateway, Network Simulator, and Issuer Simulator require `ADMIN`.
- Admin & Operations requires `ADMIN` or `OPERATIONS`.
- A user who types a restricted URL directly is redirected rather than being shown the restricted workspace.
- The dashboard workspace cards and Network Simulator shortcuts are filtered by role.

### 4. Sign-out refresh
Clearing the access token now dispatches `discover-auth-changed`, so the header, sidebar, and dashboard refresh their displayed identity and available workspaces immediately.

## Important security note
These are frontend navigation and presentation controls. They are not a replacement for Spring Security. The Spring Boot backend must continue enforcing role permissions on every protected API endpoint. A user must not gain access merely by changing browser storage or calling an API directly.

## How to run this updated frontend

1. Back up or rename your existing `discover-payment-ui` folder.
2. Extract this ZIP.
3. Open a terminal in the extracted `discover-payment-ui` folder.
4. Run `npm install`.
5. Start the Spring Boot backend as usual.
6. Run `npm run dev`.
7. Open the Vite URL shown in the terminal.

`node_modules` is intentionally excluded from this ZIP. It is generated locally by `npm install`.

## Manual verification checklist

### Merchant account
1. Sign in through POS Terminal or Merchant Portal using a `MERCHANT` account.
2. Sidebar should show Overview, POS Terminal, and Merchant Portal only.
3. Acquirer, Network, Issuer, and Admin workspaces should not appear.
4. Try navigating directly to `/admin` or `/network`; the UI should redirect away from the restricted page.
5. Sign out.

### Admin account
1. Sign in through POS Terminal or Merchant Portal using an `ADMIN` account.
2. Sidebar should show all workspaces.
3. Open Acquirer & Gateway, Network Simulator, Issuer Simulator, and Admin & Operations.

### Responsive layout
1. Open Network Simulator on a wide desktop screen.
2. Reduce the browser width gradually.
3. Workspace content should use the available width without the old duplicate left offset.
4. Summary cards should reflow from three columns to two and then one.
5. Tabs should scroll horizontally rather than squeezing their labels.
6. At mobile widths, the sidebar should use the temporary menu drawer.

## Build verification note
The modified TSX files passed syntax parsing. The uploaded project already fails `npm run build` before these changes with 146 Material UI TypeScript typing errors across the existing components; the updated project reports the same 146 errors, so this change did not increase that error count. Running Vite directly is also blocked in this environment by a missing platform-specific Rolldown binary. After extracting, run `npm install` locally and `npm run build`; if errors remain, share the terminal output so we can resolve the dependency/type mismatch separately.
