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
    <Box sx={{ height: '100%', bgcolor: '#0C1B35', color: '#EAF0FA', display: 'flex', flexDirection: 'column' }}>
      <Box sx={{ px: 2.5, py: 2.7 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.3 }}>
          <Box sx={{ width: 38, height: 38, borderRadius: 2, bgcolor: '#F36B32', display: 'grid', placeItems: 'center', fontWeight: 900, color: 'white' }}>D</Box>
          <Box>
            <Typography fontWeight={800} fontSize={15}>DISCOVER</Typography>
            <Typography fontSize={10} color="#A9B8D0" letterSpacing={1.3}>PAYMENT SIMULATOR</Typography>
          </Box>
        </Box>
      </Box>
      <Divider sx={{ borderColor: 'rgba(255,255,255,.1)' }} />
      <Typography sx={{ px: 2.5, pt: 2.5, pb: 1, color: '#8093B2', fontSize: 10, fontWeight: 800, letterSpacing: 1.4 }}>WORKSPACE</Typography>
      <List sx={{ px: 1.2, py: 0 }}>
        {items.map((item) => (
          <ListItemButton key={item.path} component={NavLink} to={item.path} onClick={onClose}
            sx={{ mb: .5, borderRadius: 2, color: '#C4D0E2', '& .MuiListItemIcon-root': { color: 'inherit', minWidth: 38 }, '&.active': { bgcolor: 'rgba(69,125,214,.22)', color: '#FFFFFF', '& .MuiListItemIcon-root': { color: '#FF8A55' } }, '&:hover': { bgcolor: 'rgba(255,255,255,.07)' } }}>
            <ListItemIcon>{item.icon}</ListItemIcon>
            <ListItemText primary={item.label} primaryTypographyProps={{ fontSize: 13, fontWeight: 650 }} />
          </ListItemButton>
        ))}
      </List>
      <Box sx={{ mt: 'auto', p: 2 }}>
        <Box sx={{ p: 1.6, borderRadius: 2, bgcolor: 'rgba(255,255,255,.06)' }}>
          <Typography fontSize={11} fontWeight={700}>SIMULATOR ENVIRONMENT</Typography>
          <Typography fontSize={10} color="#A9B8D0" sx={{ mt: .5 }}>Educational · Local development</Typography>
          <Typography fontSize={10} color="#65D6A0" sx={{ mt: 1 }}>● POS backend connected</Typography>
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