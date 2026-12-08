import { useState } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { Box } from '@mui/material';
import Header from './components/layout/Header';
import Sidebar, { drawerWidth } from './components/layout/Sidebar';
import Dashboard from './pages/dashboard/Dashboard';
import OperationsWorkspace from './pages/workspace/OperationsWorkspace';
import POSTerminal from './pages/pos/POSTerminal';
import MerchantPortal from './pages/merchant/MerchantPortal';
import ErrorBoundary from './components/ErrorBoundary';

const pages = [
  { path: '/pos', title: 'POS Terminal', description: 'A cashier-facing checkout experience for product selection, cart management, cash and simulated card payments, receipts, refunds and shift operations.', capabilities: ['Product catalogue and shopping cart', 'Cash and simulated card payment', 'Authorization response and receipt', 'Refund, reprint and shift management'] },
  { path: '/merchant', title: 'Merchant Portal', description: 'A merchant workspace for stores, terminals, sales, refunds, settlements and reporting.', capabilities: ['Merchant profile and stores', 'Terminal inventory', 'Transaction and refund history', 'Settlement reports'] },
  { path: '/acquirer', title: 'Acquirer & Gateway', description: 'Inspect merchant acquiring setup, gateway routing and payment forwarding.', capabilities: ['Acquirer configuration', 'Merchant and terminal routing', 'Network route selection', 'Authorization request trace'] },
  { path: '/network', title: 'Network Simulator', description: 'An educational simulation of Visa, Mastercard and Discover network paths. No real network connectivity is implied.', capabilities: ['Network profile selection', 'Acquirer-to-issuer routing', 'ISO 8583 message explorer', 'Request and response trace'] },
  { path: '/issuer', title: 'Issuer Simulator', description: 'An issuer-side workspace for customers, cards, accounts, balances and authorization decisions.', capabilities: ['Customer, card and account lookup', 'Authorization decisions', 'Available balance and holds', 'Risk assessment and issuer responses'] },
  { path: '/admin', title: 'Admin & Operations', description: 'Monitor simulated payment activity, risk cases, disputes and financial processing.', capabilities: ['Risk and manual review queue', 'Disputes and chargebacks', 'Clearing and settlement', 'Reconciliation and user administration'] },
];

export default function App() {
  const [mobileOpen, setMobileOpen] = useState(false);

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: 'background.default' }}>
      <Sidebar mobileOpen={mobileOpen} onClose={() => setMobileOpen(false)} />
      <Box component="main" sx={{ flexGrow: 1, minWidth: 0, ml: { md: `${drawerWidth}px` } }}>
        <Header onMenuClick={() => setMobileOpen(true)} />
        <Box sx={{ p: { xs: 2, sm: 2.5, lg: 3.5 } }}>
          <ErrorBoundary><Routes>
            <Route path="/" element={<Dashboard />} />
            {pages.map((page) => (
              <Route key={page.path} path={page.path} element={page.path === '/pos' ? <POSTerminal /> : page.path === '/merchant' ? <MerchantPortal /> : <OperationsWorkspace kind={page.path.slice(1) as 'acquirer' | 'network' | 'issuer' | 'admin'} />} />
            ))}
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes></ErrorBoundary>
        </Box>
      </Box>
    </Box>
  );
}