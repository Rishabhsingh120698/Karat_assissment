import { Box, Grid, Card, CardContent, Typography, Chip, Button, Stack, LinearProgress } from '@mui/material';
import TrendingUpRoundedIcon from '@mui/icons-material/TrendingUpRounded';
import PaymentsRoundedIcon from '@mui/icons-material/PaymentsRounded';
import TaskAltRoundedIcon from '@mui/icons-material/TaskAltRounded';
import AccountBalanceWalletRoundedIcon from '@mui/icons-material/AccountBalanceWalletRounded';
import ArrowForwardRoundedIcon from '@mui/icons-material/ArrowForwardRounded';
import { useNavigate } from 'react-router-dom';

const stats = [
  { label: 'Simulated transactions', value: '1,284', note: '+12.8% vs previous period', icon: <PaymentsRoundedIcon />, color: '#315A99' },
  { label: 'Approval rate', value: '94.6%', note: 'Illustrative sample metric', icon: <TaskAltRoundedIcon />, color: '#16845B' },
  { label: 'Processed volume', value: '₹18.42L', note: 'Sample dashboard data', icon: <AccountBalanceWalletRoundedIcon />, color: '#D98B16' },
  { label: 'Network response', value: '182 ms', note: 'Simulated average latency', icon: <TrendingUpRoundedIcon />, color: '#8A62C7' },
];

const stages = [
  ['Cardholder & POS', 'Payment initiated', 'Complete'],
  ['Merchant & Acquirer', 'Gateway receives request', 'Complete'],
  ['Payment Network', 'Route selected', 'Simulated'],
  ['Issuer', 'Authorization decision', 'Simulated'],
  ['Clearing & Settlement', 'Financial processing', 'Pending'],
];

export default function Dashboard() {
  const navigate = useNavigate();
  return (
    <Stack spacing={3}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: { xs: 'flex-start', md: 'center' }, flexDirection: { xs: 'column', md: 'row' }, gap: 2 }}>
        <Box>
          <Typography variant="h4">Payment ecosystem overview</Typography>
          <Typography color="text.secondary" sx={{ mt: .7, fontSize: 13 }}>Explore how card payments move between merchants, acquirers, networks and issuers.</Typography>
        </Box>
        <Button variant="contained" endIcon={<ArrowForwardRoundedIcon />} onClick={() => navigate('/network')}>Explore network flow</Button>
      </Box>
      <Box sx={{ p: 2, borderRadius: 3, color: 'white', background: 'linear-gradient(110deg,#102B5C 0%,#174782 65%,#E56B36 150%)' }}>
        <Typography fontSize={11} letterSpacing={1.3} fontWeight={800} sx={{ opacity: .8 }}>DISCOVER PAYMENT NETWORK SIMULATOR</Typography>
        <Typography variant="h5" sx={{ mt: 1, maxWidth: 720 }}>Understand the complete card payment journey — from cardholder to issuer and back.</Typography>
        <Typography fontSize={12} sx={{ mt: 1, opacity: .8, maxWidth: 700 }}>An educational full-stack simulator. Network names represent simulated routes, not live Visa, Mastercard or Discover connectivity.</Typography>
      </Box>
      <Grid container spacing={2}>
        {stats.map((stat) => (
          <Grid item xs={12} sm={6} xl={3} key={stat.label}>
            <Card sx={{ height: '100%' }}><CardContent>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <Typography color="text.secondary" fontSize={12} fontWeight={700}>{stat.label}</Typography>
                <Box sx={{ color: stat.color, bgcolor: `${stat.color}14`, p: 1, borderRadius: 2 }}>{stat.icon}</Box>
              </Box>
              <Typography variant="h4" sx={{ mt: 2 }}>{stat.value}</Typography>
              <Typography color="text.secondary" fontSize={11} sx={{ mt: .7 }}>{stat.note}</Typography>
            </CardContent></Card>
          </Grid>
        ))}
      </Grid>
      <Grid container spacing={2.5}>
        <Grid item xs={12} lg={7}>
          <Card sx={{ height: '100%' }}><CardContent sx={{ p: 2.5 }}>
            <Typography variant="h6">Payment lifecycle</Typography>
            <Typography color="text.secondary" fontSize={12} sx={{ mb: 2 }}>The major stages represented in this simulator</Typography>
            <Stack spacing={1.5}>
              {stages.map(([name, detail, status], index) => (
                <Box key={name} sx={{ display: 'flex', alignItems: 'center', gap: 1.5 }}>
                  <Box sx={{ width: 30, height: 30, flexShrink: 0, borderRadius: '50%', bgcolor: index < 2 ? '#E7F5EE' : '#EDF1F7', color: index < 2 ? '#16845B' : '#315A99', display: 'grid', placeItems: 'center', fontWeight: 800, fontSize: 12 }}>{index + 1}</Box>
                  <Box sx={{ flexGrow: 1 }}>
                    <Typography fontSize={13} fontWeight={750}>{name}</Typography>
                    <Typography fontSize={11} color="text.secondary">{detail}</Typography>
                  </Box>
                  <Chip size="small" label={status} color={index < 2 ? 'success' : 'default'} variant="outlined" />
                </Box>
              ))}
            </Stack>
          </CardContent></Card>
        </Grid>
        <Grid item xs={12} lg={5}>
          <Card sx={{ height: '100%' }}><CardContent sx={{ p: 2.5 }}>
            <Typography variant="h6">Explore the ecosystem</Typography>
            <Typography color="text.secondary" fontSize={12} sx={{ mb: 2 }}>Open a simulator workspace</Typography>
            <Stack spacing={1}>
              {[['POS Terminal', '/pos'], ['Acquirer & Gateway', '/acquirer'], ['Network Simulator', '/network'], ['Issuer Simulator', '/issuer']].map(([label, path]) => (
                <Button key={path} variant="outlined" color="inherit" endIcon={<ArrowForwardRoundedIcon />} onClick={() => navigate(path)} sx={{ justifyContent: 'space-between', borderColor: '#E3E9F1', color: '#243650', py: 1.1 }}>{label}</Button>
              ))}
            </Stack>
          </CardContent></Card>
        </Grid>
      </Grid>
      <Card><CardContent sx={{ p: 2.5 }}>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
          <Box><Typography variant="h6">Simulator readiness</Typography><Typography color="text.secondary" fontSize={11}>Illustrative project setup indicators</Typography></Box>
          <Chip label="Development" color="info" size="small" />
        </Box>
        <Typography fontSize={12} sx={{ mb: .7 }}>Frontend foundation</Typography>
        <LinearProgress variant="determinate" value={35} sx={{ height: 7, borderRadius: 8 }} />
        <Typography color="text.secondary" fontSize={10} sx={{ mt: .8 }}>Sample indicators only; not live backend health or production readiness.</Typography>
      </CardContent></Card>
    </Stack>
  );
}