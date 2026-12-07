import { AppBar, Toolbar, IconButton, Typography, Box, Chip, Avatar, InputBase } from '@mui/material';
import MenuRoundedIcon from '@mui/icons-material/MenuRounded';
import SearchRoundedIcon from '@mui/icons-material/SearchRounded';
import NotificationsNoneRoundedIcon from '@mui/icons-material/NotificationsNoneRounded';

interface HeaderProps { onMenuClick: () => void; }

export default function Header({ onMenuClick }: HeaderProps) {
  return (
    <AppBar position="sticky" elevation={0} color="inherit" sx={{ borderBottom: '1px solid #E7ECF3', bgcolor: 'rgba(255,255,255,.94)', backdropFilter: 'blur(12px)' }}>
      <Toolbar sx={{ minHeight: '70px !important', gap: 1.5 }}>
        <IconButton onClick={onMenuClick} sx={{ display: { md: 'none' } }}><MenuRoundedIcon /></IconButton>
        <Box sx={{ display: { xs: 'none', sm: 'flex' }, alignItems: 'center', gap: 1, px: 1.3, py: .8, bgcolor: '#F4F6FA', borderRadius: 2, width: 250 }}>
          <SearchRoundedIcon sx={{ color: '#8090A6', fontSize: 19 }} />
          <InputBase placeholder="Search simulator..." sx={{ fontSize: 12, width: '100%' }} />
        </Box>
        <Box sx={{ flexGrow: 1 }} />
        <Chip label="LOCAL SIMULATOR" size="small" sx={{ bgcolor: '#EAF6F0', color: '#16845B', fontWeight: 800, fontSize: 9, letterSpacing: .5 }} />
        <IconButton><NotificationsNoneRoundedIcon /></IconButton>
        <Avatar sx={{ width: 34, height: 34, bgcolor: '#173B73', fontSize: 13 }}>AD</Avatar>
        <Box sx={{ display: { xs: 'none', sm: 'block' } }}>
          <Typography fontSize={12} fontWeight={800}>Administrator</Typography>
          <Typography fontSize={10} color="text.secondary">System operator</Typography>
        </Box>
      </Toolbar>
    </AppBar>
  );
}