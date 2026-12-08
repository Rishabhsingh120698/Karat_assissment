import { AppBar, Toolbar, IconButton, Typography, Box, Chip, Avatar, InputBase } from '@mui/material';
import { useEffect, useState } from 'react';
import MenuRoundedIcon from '@mui/icons-material/MenuRounded';
import SearchRoundedIcon from '@mui/icons-material/SearchRounded';
import NotificationsNoneRoundedIcon from '@mui/icons-material/NotificationsNoneRounded';

interface HeaderProps { onMenuClick: () => void; }

export default function Header({ onMenuClick }: HeaderProps) {
  const [identity, setIdentity] = useState({ username: 'Local simulator', role: 'Not signed in' });
  useEffect(() => {
    const refreshIdentity = () => setIdentity({ username: sessionStorage.getItem('discover_username') || 'Local simulator', role: sessionStorage.getItem('discover_role') || 'Not signed in' });
    refreshIdentity();
    window.addEventListener('storage', refreshIdentity);
    window.addEventListener('discover-auth-changed', refreshIdentity);
    return () => { window.removeEventListener('storage', refreshIdentity); window.removeEventListener('discover-auth-changed', refreshIdentity); };
  }, []);
  return (
    <AppBar position="sticky" elevation={0} color="inherit" sx={{ borderBottom: '1px solid #E7ECF3', bgcolor: 'rgba(255,255,255,.96)', backdropFilter: 'blur(12px)' }}>
      <Toolbar sx={{ minHeight: '70px !important', gap: 1.5 }}>
        <IconButton onClick={onMenuClick} sx={{ display: { md: 'none' } }}><MenuRoundedIcon /></IconButton>
        <Box sx={{ display: { xs: 'none', sm: 'flex' }, alignItems: 'center', gap: 1, px: 1.3, py: .8, bgcolor: '#FFF5F0', borderRadius: 2, width: 250 }}>
          <SearchRoundedIcon sx={{ color: '#8090A6', fontSize: 19 }} />
          <InputBase placeholder="Search simulator..." sx={{ fontSize: 12, width: '100%' }} />
        </Box>
        <Box sx={{ flexGrow: 1 }} />
        <Chip label="LOCAL PAYMENT LAB" size="small" sx={{ bgcolor: '#EAF7EF', color: '#16845B', fontWeight: 850, fontSize: 9, letterSpacing: .5, borderRadius: 99 }} />
        <IconButton><NotificationsNoneRoundedIcon /></IconButton>
        <Avatar sx={{ width: 34, height: 34, bgcolor: '#F36F3D', fontSize: 13 }}>{identity.username.slice(0, 2).toUpperCase()}</Avatar>
        <Box sx={{ display: { xs: 'none', md: 'block' }, maxWidth: 140 }}>
          <Typography fontSize={12} fontWeight={800} noWrap>{identity.username}</Typography>
          <Typography fontSize={10} color="text.secondary" noWrap>{identity.role}</Typography>
        </Box>
      </Toolbar>
    </AppBar>
  );
}