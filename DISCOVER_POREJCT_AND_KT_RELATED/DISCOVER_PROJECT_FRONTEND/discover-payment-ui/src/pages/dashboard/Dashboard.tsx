import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Alert, Avatar, Box, Button, Card, CardContent, Chip, Divider, Grid, Paper, Stack, Typography } from '@mui/material';
import { Activity, ArrowUpRight, ArrowRight, Banknote, CheckCircle2, CreditCard, Network, ShieldCheck, Store, Workflow } from 'lucide-react';
import { api, errorMessage } from '../../services/posApi';

type Health = { ok: boolean; message: string };
const modules = [
  { title:'POS Terminal', desc:'Cashier checkout, card and cash tenders, shifts and receipts.', path:'/pos', icon:<CreditCard size={20}/>, color:'#D96F3C', tag:'FRONT OF HOUSE' },
  { title:'Merchant Portal', desc:'Merchant sales, transactions, refunds, terminals and settlements.', path:'/merchant', icon:<Store size={20}/>, color:'#398A83', tag:'MERCHANT EXPERIENCE' },
  { title:'Acquirer & Gateway', desc:'Merchant onboarding, acquirer setup, networks and routing rules.', path:'/acquirer', icon:<Banknote size={20}/>, color:'#5174B8', tag:'ACQUIRING' },
  { title:'Network Simulator', desc:'ISO 8583 message lab, bitmap inspection and gateway authorization.', path:'/network', icon:<Network size={20}/>, color:'#D97742', tag:'PAYMENT NETWORK' },
  { title:'Issuer Simulator', desc:'Cardholders, issued cards, accounts and authorization decisions.', path:'/issuer', icon:<CreditCard size={20}/>, color:'#6A67B5', tag:'ISSUER PROCESSING' },
  { title:'Admin & Operations', desc:'Risk, manual reviews, disputes, clearing and settlement.', path:'/admin', icon:<ShieldCheck size={20}/>, color:'#60758F', tag:'BACK OFFICE' },
];
const stages = [
  ['01','Cardholder & POS','Payment initiated at the merchant terminal','Merchant'],
  ['02','Acquirer & Gateway','Merchant credentials and routing are evaluated','Acquirer'],
  ['03','Payment Network','ISO 8583 message is prepared and forwarded','Network'],
  ['04','Issuer','Card, account, balance and risk checks determine the response','Issuer'],
  ['05','Clearing & Settlement','Approved transactions move through financial processing','Operations'],
];
export default function Dashboard() {
  const navigate=useNavigate();
  const [role,setRole]=useState(sessionStorage.getItem('discover_role') || '');
  useEffect(() => {
    const refreshRole = () => setRole(sessionStorage.getItem('discover_role') || '');
    window.addEventListener('discover-auth-changed', refreshRole);
    window.addEventListener('storage', refreshRole);
    return () => {
      window.removeEventListener('discover-auth-changed', refreshRole);
      window.removeEventListener('storage', refreshRole);
    };
  }, []);
  const visibleModules = modules.filter(m => {
    if (role === 'ADMIN') return true;
    if (role === 'OPERATIONS') return m.path === '/admin';
    if (role === 'MERCHANT') return m.path === '/pos' || m.path === '/merchant';
    return m.path === '/pos' || m.path === '/merchant';
  });
  const [health,setHealth]=useState<Health>({ok:false,message:'Checking local backend…'}); const [txCount,setTxCount]=useState('—'); const [txError,setTxError]=useState('');
  useEffect(()=>{let live=true;api.get('/api/health').then(r=>{if(live)setHealth({ok:true,message:typeof r.data==='string'?r.data:'Spring Boot API is responding'});}).catch(e=>{if(live)setHealth({ok:false,message:errorMessage(e)});});api.get('/api/pos/transactions').then(r=>{if(live){const d=Array.isArray(r.data)?r.data:Array.isArray(r.data?.content)?r.data.content:[];setTxCount(String(d.length));}}).catch(e=>{if(live)setTxError(errorMessage(e));});return()=>{live=false;};},[]);
  return <Stack spacing={3} className="dashboard-page">
    <Box className="dashboard-hero">
      <Box className="dashboard-hero-shade"/>
      <Box className="dashboard-hero-content"><Typography className="eyebrow">DISCOVER PAYMENT SIMULATOR · LOCAL ENVIRONMENT</Typography><Typography variant="h3" fontWeight={900} maxWidth={680}>One transaction.<br/>A complete payment journey.</Typography><Typography className="dashboard-hero-text">Explore the flow from merchant checkout through acquiring, network messaging and issuer authorization — then follow the transaction into operations.</Typography><Stack direction="row" gap={1.2} mt={2.5} flexWrap="wrap"><Button variant="contained" onClick={()=>navigate('/pos')} endIcon={<ArrowUpRight size={16}/>} className="hero-primary">Open POS terminal</Button> {role === 'ADMIN' && <Button variant="outlined" onClick={()=>navigate('/network')} className="hero-secondary">Explore ISO 8583 lab</Button>}</Stack></Box>
      <Box className="hero-photo-credit">Illustrative retail payment photography</Box>
    </Box>
    <Grid container spacing={1.6}>
      <Grid size={{ xs: 12, sm: 4 }}><Paper className="overview-metric"><Avatar sx={{bgcolor:'#E9F0FF',color:'#244C86'}}><Activity size={19}/></Avatar><Box><Typography className="metric-label">BACKEND CONNECTION</Typography><Typography fontWeight={850} fontSize={18}>{health.ok?'Connected':'Unavailable'}</Typography><Typography color="text.secondary" fontSize={11}>{health.ok?'Local Spring Boot API':'Check backend and port 8080'}</Typography></Box></Paper></Grid>
      <Grid size={{ xs: 12, sm: 4 }}><Paper className="overview-metric"><Avatar sx={{bgcolor:'#E8F6EF',color:'#16845B'}}><Workflow size={19}/></Avatar><Box><Typography className="metric-label">POS TRANSACTIONS</Typography><Typography fontWeight={850} fontSize={18}>{txCount}</Typography><Typography color="text.secondary" fontSize={11}>Records returned by the local API</Typography></Box></Paper></Grid>
      <Grid size={{ xs: 12, sm: 4 }}><Paper className="overview-metric"><Avatar sx={{bgcolor:'#FFF1E8',color:'#C76A36'}}><ShieldCheck size={19}/></Avatar><Box><Typography className="metric-label">ENVIRONMENT</Typography><Typography fontWeight={850} fontSize={18}>Educational</Typography><Typography color="text.secondary" fontSize={11}>No live card-network connectivity</Typography></Box></Paper></Grid>
    </Grid>
    {!health.ok&&<Alert severity="warning">Backend health check did not succeed: {health.message}. Start your Spring Boot application and check VITE_API_BASE_URL.</Alert>}
    {txError&&<Alert severity="info">Transaction count is not available for the current user: {txError}</Alert>}
    <Box><Stack direction="row" alignItems="end" justifyContent="space-between" mb={1.7}><Box><Typography className="section-kicker">YOUR WORKSPACES</Typography><Typography variant="h5" fontWeight={850}>Explore the payment ecosystem</Typography><Typography color="text.secondary" fontSize={12}>Workspaces are filtered according to your signed-in role ({role || 'not signed in'}).</Typography></Box><Chip label={`${visibleModules.length} available workspaces`} variant="outlined"/></Stack><Grid container spacing={1.7}>{visibleModules.map(m=><Grid size={{ xs: 12, sm: 6, xl: 4 }} key={m.path}><Card className="module-card" onClick={()=>navigate(m.path)}><CardContent sx={{p:2.2}}><Stack direction="row" justifyContent="space-between" alignItems="center"><Avatar variant="rounded" sx={{bgcolor:`${m.color}16`,color:m.color,width:44,height:44}}>{m.icon}</Avatar><Typography className="module-tag">{m.tag}</Typography></Stack><Typography fontWeight={850} fontSize={17} mt={2}>{m.title}</Typography><Typography color="text.secondary" fontSize={12} lineHeight={1.6} mt={.6} minHeight={40}>{m.desc}</Typography><Stack direction="row" alignItems="center" justifyContent="space-between" mt={2}><Typography fontSize={12} color={m.color} fontWeight={800}>Open workspace</Typography><Avatar sx={{width:28,height:28,bgcolor:'#F1F4F8',color:'#3D526E'}}><ArrowRight size={15}/></Avatar></Stack></CardContent></Card></Grid>)}</Grid></Box>
    <Grid container spacing={2}><Grid size={{ xs: 12, lg: 7 }}><Paper className="lifecycle-card"><Typography className="section-kicker">END-TO-END PAYMENT FLOW</Typography><Typography variant="h6" fontWeight={850}>Follow an authorization</Typography><Typography color="text.secondary" fontSize={12} mb={2}>A simplified view of the components represented in this simulator.</Typography><Stack spacing={0}>{stages.map(([n,t,d,role],i)=><Box key={n} className="lifecycle-step"><Avatar className={`step-number ${i===4?'last':''}`}>{n}</Avatar><Box flex={1}><Typography fontWeight={800} fontSize={13}>{t}</Typography><Typography color="text.secondary" fontSize={11}>{d}</Typography></Box><Chip size="small" label={role} variant="outlined"/><Box className="step-connector"/></Box>)}</Stack></Paper></Grid><Grid size={{ xs: 12, lg: 5 }}><Paper className="readiness-card"><Box className="readiness-visual"><Box className="readiness-glow"/><Avatar className="readiness-icon"><Network size={27}/></Avatar></Box><Typography className="section-kicker" mt={2}>LEARNING & EXPLORATION</Typography><Typography variant="h6" fontWeight={850}>Understand every layer</Typography><Typography color="text.secondary" fontSize={12} lineHeight={1.7} mt={.6}>Use the ISO 8583 lab to inspect MTIs, bitmaps and raw data. Then compare the network response with the issuer and operations views.</Typography>{role === 'ADMIN' && <Button fullWidth variant="contained" onClick={()=>navigate('/network')} endIcon={<ArrowUpRight size={16}/>} sx={{mt:2}}>Launch Network Simulator</Button>}<Divider sx={{my:2}}/><Stack direction="row" alignItems="center" gap={1}><CheckCircle2 size={16} color="#16845B"/><Typography fontSize={11} color="text.secondary">Local-only educational payment simulation</Typography></Stack></Paper></Grid></Grid>
  </Stack>;
}
