import { useState } from 'react';
import type { ReactNode } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { Box } from '@mui/material';
import Header from './components/layout/Header';
import Sidebar from './components/layout/Sidebar';
import Dashboard from './pages/dashboard/Dashboard';
import OperationsWorkspace from './pages/workspace/OperationsWorkspace';
import POSTerminal from './pages/pos/POSTerminal';
import MerchantPortal from './pages/merchant/MerchantPortal';
import ErrorBoundary from './components/ErrorBoundary';

function RoleGuard({ allowedRoles, children }: { allowedRoles: string[]; children: ReactNode }) {
  const role = sessionStorage.getItem('discover_role') || '';
  if (!role) return <Navigate to="/pos" replace />;
  if (!allowedRoles.includes(role)) return <Navigate to={role === 'MERCHANT' ? '/pos' : '/'} replace />;
  return <>{children}</>;
}

export default function App() {
  const [mobileOpen, setMobileOpen] = useState(false);

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', width: '100%', minWidth: 0, bgcolor: 'background.default' }}>
      <Sidebar mobileOpen={mobileOpen} onClose={() => setMobileOpen(false)} />
      <Box component="main" sx={{ flexGrow: 1, minWidth: 0, width: 'auto' }}>
        <Header onMenuClick={() => setMobileOpen(true)} />
        <Box sx={{ p: { xs: 1.5, sm: 2, md: 2.5, lg: 3.5 }, minWidth: 0, width: '100%' }}>
          <ErrorBoundary>
            <Routes>
              <Route path="/" element={<Dashboard />} />
              {/* POS and Merchant Portal contain their own sign-in forms. */}
              <Route path="/pos" element={<POSTerminal />} />
              <Route path="/merchant" element={<MerchantPortal />} />
              {/* Administrative workspaces are hidden and route-protected by role. */}
              <Route path="/acquirer" element={<RoleGuard allowedRoles={['ADMIN']}><OperationsWorkspace kind="acquirer" /></RoleGuard>} />
              <Route path="/network" element={<RoleGuard allowedRoles={['ADMIN']}><OperationsWorkspace kind="network" /></RoleGuard>} />
              <Route path="/issuer" element={<RoleGuard allowedRoles={['ADMIN']}><OperationsWorkspace kind="issuer" /></RoleGuard>} />
              <Route path="/admin" element={<RoleGuard allowedRoles={['ADMIN', 'OPERATIONS']}><OperationsWorkspace kind="admin" /></RoleGuard>} />
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </ErrorBoundary>
        </Box>
      </Box>
    </Box>
  );
}
