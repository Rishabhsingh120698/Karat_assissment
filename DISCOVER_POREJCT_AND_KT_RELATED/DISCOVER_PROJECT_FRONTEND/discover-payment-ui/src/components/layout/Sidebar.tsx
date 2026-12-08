import { Drawer, List, ListItemButton, ListItemIcon, ListItemText, Box, Typography, Divider, useMediaQuery } from '@mui/material';
import { useTheme } from '@mui/material/styles';
import { NavLink } from 'react-router-dom';
import DashboardRoundedIcon from '@mui/icons-material/DashboardRounded';
import PointOfSaleRoundedIcon from '@mui/icons-material/PointOfSaleRounded';
import StorefrontRoundedIcon from '@mui/icons-material/StorefrontRounded';
import AccountBalanceRoundedIcon from '@mui/icons-material/AccountBalanceRounded';
import HubRoundedIcon from '@mui/icons-material/HubRounded';
import CreditCardRoundedIcon from '@mui/icons-material/CreditCardRounded';
import AdminPanelSettingsRoundedIcon from '@mui/icons-material/AdminPanelSettingsRounded';

export const drawerWidth = 264;

const items = [
  { label: 'Overview', path: '/', icon: <DashboardRoundedIcon /> },
  { label: 'POS Terminal', path: '/pos', icon: <PointOfSaleRoundedIcon /> },
  { label: 'Merchant Portal', path: '/merchant', icon: <StorefrontRoundedIcon /> },
  { label: 'Acquirer & Gateway', path: '/acquirer', icon: <AccountBalanceRoundedIcon /> },
  { label: 'Network Simulator', path: '/network', icon: <HubRoundedIcon /> },
  { label: 'Issuer Simulator', path: '/issuer', icon: <CreditCardRoundedIcon /> },
  { label: 'Admin & Operations', path: '/admin', icon: <AdminPanelSettingsRoundedIcon /> },
];

interface SidebarProps { mobileOpen: boolean; onClose: () => void; }

export default function Sidebar({ mobileOpen, onClose }: SidebarProps) {
  const theme = useTheme();
  const isDesktop = useMediaQuery(theme.breakpoints.up('md'));
  const content = (
    <Box sx={{ height: '100%', bgcolor: '#FFFFFF', color: '#17243A', display: 'flex', flexDirection: 'column' }}>
      <Box sx={{ px: 2.5, py: 2.7 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.3 }}>
          <Box sx={{ width: 38, height: 38, borderRadius: 2, bgcolor: '#F36F3D', display: 'grid', placeItems: 'center', fontWeight: 900, color: 'white' }}>D</Box>
          <Box>
            <Typography fontWeight={900} fontSize={15} letterSpacing={-.3}>DISCOVER PAY</Typography>
            <Typography fontSize={10} color="#8792A4" letterSpacing={1.1}>PAYMENT STUDIO</Typography>
          </Box>
        </Box>
      </Box>
      <Divider sx={{ borderColor: '#F0E8E2' }} />
      <Typography sx={{ px: 2.5, pt: 2.5, pb: 1, color: '#A0A8B5', fontSize: 10, fontWeight: 800, letterSpacing: 1.4 }}>WORKSPACE</Typography>
      <List sx={{ px: 1.2, py: 0 }}>
        {items.map((item) => (
          <ListItemButton key={item.path} component={NavLink} to={item.path} onClick={onClose}
            sx={{ mb: .5, borderRadius: 2, color: '#536176', '& .MuiListItemIcon-root': { color: 'inherit', minWidth: 38 }, '&.active': { bgcolor: '#FFF0E9', color: '#D9572B', '& .MuiListItemIcon-root': { color: '#F36F3D' } }, '&:hover': { bgcolor: '#FFF7F3' } }}>
            <ListItemIcon>{item.icon}</ListItemIcon>
            <ListItemText primary={item.label} sx={{ '& .MuiListItemText-primary': { fontSize: 13, fontWeight: 650 } }} />
          </ListItemButton>
        ))}
      </List>
      <Box sx={{ mt: 'auto', p: 2 }}>
        <Box sx={{ p: 1.6, borderRadius: 2, bgcolor: '#FFF4EE' }}>
          <Typography fontSize={11} fontWeight={700}>SIMULATOR ENVIRONMENT</Typography>
          <Typography fontSize={10} color="#778397" sx={{ mt: .5 }}>Educational · Local development</Typography>
          <Typography fontSize={10} color="#21845C" sx={{ mt: 1 }}>● API status shown in Overview</Typography>
        </Box>
      </Box>
    </Box>
  );
  return (
    <Drawer variant={isDesktop ? 'permanent' : 'temporary'} open={isDesktop || mobileOpen} onClose={onClose}
      ModalProps={{ keepMounted: true }}
      sx={{ width: { md: drawerWidth }, flexShrink: 0, '& .MuiDrawer-paper': { width: drawerWidth, boxSizing: 'border-box', border: 0 } }}>
      {content}
    </Drawer>
  );
}