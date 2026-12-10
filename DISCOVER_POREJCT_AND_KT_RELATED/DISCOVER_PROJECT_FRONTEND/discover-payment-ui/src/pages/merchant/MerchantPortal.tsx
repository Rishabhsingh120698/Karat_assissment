import { useCallback, useEffect, useMemo, useState } from 'react';
import type { ReactNode } from 'react';
import {
  Alert, Box, Button, Card, CardContent, Chip, CircularProgress,
  Grid, Paper, Stack, Tab, Tabs, TextField, Typography,
} from '@mui/material';
import StorefrontRoundedIcon from '@mui/icons-material/StorefrontRounded';
import ReceiptLongRoundedIcon from '@mui/icons-material/ReceiptLongRounded';
import AccountBalanceRoundedIcon from '@mui/icons-material/AccountBalanceRounded';
import PointOfSaleRoundedIcon from '@mui/icons-material/PointOfSaleRounded';
import DownloadRoundedIcon from '@mui/icons-material/DownloadRounded';
import RefreshRoundedIcon from '@mui/icons-material/RefreshRounded';
import { login, setAccessToken, errorMessage, api } from '../../services/posApi';
import type { LoginResponse } from '../../services/posApi';
import { downloadMerchantStatement, getMerchantPortalResource } from '../../services/merchantPortalApi';

type Row = Record<string, unknown>;
type Section = 'dashboard' | 'transactions' | 'refunds' | 'settlements' | 'stores' | 'terminals' | 'profile';
const sections: { key: Section; label: string }[] = [
  { key: 'dashboard', label: 'Dashboard' },
  { key: 'transactions', label: 'Transactions' },
  { key: 'refunds', label: 'Refunds' },
  { key: 'settlements', label: 'Settlements' },
  { key: 'stores', label: 'Stores' },
  { key: 'terminals', label: 'POS terminals' },
  { key: 'profile', label: 'Profile' },
];

function asObject(value: unknown): Row {
  return value && typeof value === 'object' && !Array.isArray(value) ? value as Row : {};
}
function asRows(value: unknown): Row[] {
  if (Array.isArray(value)) return value.map(asObject);
  const obj = asObject(value);
  for (const key of ['content', 'items', 'records', 'transactions', 'refunds', 'settlements', 'data']) {
    if (Array.isArray(obj[key])) return (obj[key] as unknown[]).map(asObject);
  }
  return [];
}
function display(value: unknown): string {
  if (value === null || value === undefined || value === '') return '—';
  if (typeof value === 'object') {
    const obj = asObject(value);
    const preferred = ['displayName', 'storeName', 'terminalName', 'merchantCode', 'storeCode', 'terminalCode', 'city', 'status'];
    const summary = preferred.filter(key => obj[key] !== undefined && obj[key] !== null)
      .map(key => `${titleCase(key)}: ${String(obj[key])}`).join(' · ');
    return summary || 'Details available';
  }
  return String(value);
}
function titleCase(value: string) {
  return value.replace(/([A-Z])/g, ' $1').replace(/_/g, ' ').replace(/^./, c => c.toUpperCase());
}
function Metric({ label, value, icon }: { label: string; value: string; icon: ReactNode }) {
  return <Card sx={{ height: '100%' }}><CardContent>
    <Stack direction="row" justifyContent="space-between" alignItems="center">
      <Typography color="text.secondary" fontSize={12} fontWeight={700}>{label}</Typography>
      <Box sx={{ color: 'primary.main', bgcolor: '#EDF3FC', p: 1, borderRadius: 2 }}>{icon}</Box>
    </Stack>
    <Typography variant="h5" sx={{ mt: 1.5, overflowWrap: 'anywhere' }}>{value}</Typography>
  </CardContent></Card>;
}

export default function MerchantPortal() {
  const [section, setSection] = useState<Section>('dashboard');
  const [user, setUser] = useState<LoginResponse | null>(null);
  const [username, setUsername] = useState('merchant01');
  const [password, setPassword] = useState('');
  const [payload, setPayload] = useState<Record<string, unknown>>({});
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [from, setFrom] = useState('');
  const [to, setTo] = useState('');
  const [page, setPage] = useState(0);

  const loadSection = useCallback(async (target: Section = section) => {
    if (!user) return;
    setBusy(true); setError(''); setNotice('');
    try {
      let data: unknown;
      if (target === 'dashboard') data = await getMerchantPortalResource('dashboard');
      else if (target === 'transactions' || target === 'refunds') {
        const params: Record<string, unknown> = { page, size: 20 };
        if (target === 'transactions' && from) params.from = `${from}T00:00:00`;
        if (target === 'transactions' && to) params.to = `${to}T23:59:59`;
        data = await getMerchantPortalResource(target, params);
      } else if (target === 'settlements' || target === 'stores' || target === 'terminals' || target === 'profile') {
        data = await getMerchantPortalResource(target);
      }
      setPayload(current => ({ ...current, [target]: data }));
    } catch (e) { setError(errorMessage(e)); }
    finally { setBusy(false); }
  }, [user, section, page, from, to]);

  useEffect(() => {
    const token = sessionStorage.getItem('discover_access_token');
    if (!token) return;
    void api.get('/api/auth/me').then(({ data }) => {
      setUser({ tokenType: 'Bearer', accessToken: token, expiresInSeconds: 0, userId: data.userId, username: data.username, email: data.email, role: data.role });
    }).catch(() => setAccessToken(null));
  }, []);

  useEffect(() => { if (user) void loadSection(section); }, [user, section, loadSection]);

  async function handleLogin() {
    setBusy(true); setError('');
    try {
      const result = await login(username.trim(), password);
      if (result.role !== 'MERCHANT' && result.role !== 'ADMIN') throw new Error('Merchant Portal requires a MERCHANT or ADMIN account.');
      setUser(result); setPassword('');
      setNotice(`Signed in as ${result.username}`);
    } catch (e) { setError(errorMessage(e)); }
    finally { setBusy(false); }
  }

  async function handleExport() {
    setBusy(true); setError('');
    try { await downloadMerchantStatement(); setNotice('CSV statement downloaded.'); }
    catch (e) { setError(errorMessage(e)); }
    finally { setBusy(false); }
  }

  function signOut() {
    setAccessToken(null); setUser(null); setPayload({}); setNotice('Signed out.');
  }

  const current = payload[section];
  const rows = useMemo(() => asRows(current), [current]);
  const dashboard = asObject(payload.dashboard);
  const metrics = Object.entries(dashboard).filter(([, value]) => value === null || ['string', 'number', 'boolean'].includes(typeof value)).slice(0, 8);

  if (!user) return <Card sx={{ maxWidth: 560, mx: 'auto', mt: 4 }}><CardContent>
    <Typography variant="h4" sx={{ mb: 1 }}>Merchant Portal sign-in</Typography>
    <Typography color="text.secondary" sx={{ mb: 2 }}>Sign in with your existing backend merchant account. Portal data is loaded using your JWT.</Typography>
    {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
    <Stack spacing={2}>
      <TextField label="Username" value={username} onChange={e => setUsername(e.target.value)} autoComplete="username" />
      <TextField label="Password" type="password" value={password} onChange={e => setPassword(e.target.value)} autoComplete="current-password" />
      <Button variant="contained" disabled={busy || !username.trim() || !password} onClick={handleLogin}>{busy ? 'Signing in…' : 'Sign in to Merchant Portal'}</Button>
    </Stack>
  </CardContent></Card>;

  return <Stack spacing={2.5}>
    <Box className="merchant-photo-banner"><Box><Typography className="eyebrow">MERCHANT EXPERIENCE</Typography><Typography variant="h5" fontWeight={900} color="white">Your business. Every payment. One view.</Typography><Typography color="rgba(255,255,255,.8)" fontSize={12}>A merchant workspace connected to your local payment platform.</Typography></Box></Box>
    <Stack direction={{ xs: 'column', md: 'row' }} justifyContent="space-between" alignItems={{ md: 'center' }} spacing={1}>
      <Box><Typography variant="h4">Merchant Portal</Typography><Typography color="text.secondary" sx={{ mt: .5 }}>Backend-connected merchant workspace · {user.username}</Typography></Box>
      <Stack direction="row" spacing={1}>
        <Button variant="outlined" startIcon={<RefreshRoundedIcon />} onClick={() => void loadSection()} disabled={busy}>Refresh</Button>
        <Button color="inherit" onClick={signOut}>Sign out</Button>
      </Stack>
    </Stack>
    <Alert severity="info">This portal reads merchant-scoped data from your local Spring Boot backend. The backend identifies the merchant from the signed-in JWT; the browser does not send a merchant ID.</Alert>
    {error && <Alert severity="error" onClose={() => setError('')}>{error}</Alert>}
    {notice && <Alert severity="success" onClose={() => setNotice('')}>{notice}</Alert>}
    <Paper variant="outlined" sx={{ px: 1, borderRadius: 2 }}>
      <Tabs value={section} onChange={(_, value: Section) => { setPage(0); setSection(value); }} variant="scrollable" scrollButtons="auto">
        {sections.map(item => <Tab key={item.key} value={item.key} label={item.label} />)}
      </Tabs>
    </Paper>
    {busy && <LinearLoading />}
    {section === 'dashboard' && <>
      <Grid container spacing={2}>
        <Grid size={{ xs: 12, sm: 6, lg: 3 }}><Metric label="Merchant" value={display(dashboard.merchantName ?? dashboard.merchantCode ?? user.username)} icon={<StorefrontRoundedIcon />} /></Grid>
        <Grid size={{ xs: 12, sm: 6, lg: 3 }}><Metric label="Transactions" value={display(dashboard.transactionCount ?? dashboard.totalTransactions ?? '—')} icon={<ReceiptLongRoundedIcon />} /></Grid>
        <Grid size={{ xs: 12, sm: 6, lg: 3 }}><Metric label="Sales / Volume" value={display(dashboard.transactionAmount ?? '—')} icon={<AccountBalanceRoundedIcon />} /></Grid>
        <Grid size={{ xs: 12, sm: 6, lg: 3 }}><Metric label="Approved" value={display(dashboard.approvedCount ?? '—')} icon={<PointOfSaleRoundedIcon />} /></Grid>
      </Grid>
      <Card><CardContent>
        <Typography variant="h6">Business performance overview</Typography>
        <Typography color="text.secondary" fontSize={12} sx={{ mb: 1 }}>A live summary of the activity recorded for your merchant account.</Typography>
        {metrics.length ? <Grid container spacing={1.5}>{metrics.map(([key, value]) => <Grid key={key} size={{ xs: 12, sm: 6, md: 4 }}><Paper variant="outlined" sx={{ p: 1.5 }}><Typography color="text.secondary" fontSize={11}>{titleCase(key)}</Typography><Typography fontWeight={700}>{display(value)}</Typography></Paper></Grid>)}</Grid> : <Typography color="text.secondary" fontSize={13}>No dashboard data returned yet. Check the backend response or refresh.</Typography>}
      </CardContent></Card>
    </>}
    {(section === 'transactions' || section === 'refunds') && <Card><CardContent>
      <Stack direction={{ xs: 'column', md: 'row' }} justifyContent="space-between" alignItems={{ md: 'center' }} spacing={1} sx={{ mb: 2 }}>
        <Box><Typography variant="h6">{section === 'transactions' ? 'Payment transactions' : 'Refund history'}</Typography><Typography color="text.secondary" fontSize={12}>Newest records · 20 per page</Typography></Box>
        <Stack direction="row" spacing={1} flexWrap="wrap">
          <TextField size="small" type="date" label="From" slotProps={{ inputLabel: { shrink: true } }} value={from} onChange={e => setFrom(e.target.value)} />
          <TextField size="small" type="date" label="To" slotProps={{ inputLabel: { shrink: true } }} value={to} onChange={e => setTo(e.target.value)} />
          <Button variant="contained" onClick={() => { setPage(0); void loadSection(section); }}>Apply</Button>
        </Stack>
      </Stack>
      <DataTable rows={rows} />
      <Stack direction="row" justifyContent="flex-end" spacing={1} sx={{ mt: 2 }}>
        <Button disabled={page === 0 || busy} onClick={() => setPage(p => Math.max(0, p - 1))}>Previous</Button>
        <Chip label={`Page ${page + 1}`} />
        <Button disabled={rows.length < 20 || busy} onClick={() => setPage(p => p + 1)}>Next</Button>
      </Stack>
    </CardContent></Card>}
    {['settlements', 'stores', 'terminals', 'profile'].includes(section) && <Card><CardContent>
      <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 2 }}>
        <Box><Typography variant="h6">{titleCase(section)}</Typography><Typography color="text.secondary" fontSize={12}>Business information linked to your merchant account</Typography></Box>
        {section === 'settlements' && <Button startIcon={<DownloadRoundedIcon />} onClick={handleExport} disabled={busy}>Export transactions CSV</Button>}
      </Stack>
      {section === 'profile' ? <DataTable rows={[asObject(current)]} /> : <DataTable rows={rows} />}
    </CardContent></Card>}
    <Typography color="text.secondary" fontSize={11}>Educational local simulator · No live card-network connectivity or real-money settlement.</Typography>
  </Stack>;
}

function LinearLoading() {
  return <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, color: 'text.secondary' }}><CircularProgress size={17} /><Typography fontSize={12}>Loading merchant data…</Typography></Box>;
}

function DataTable({ rows }: { rows: Row[] }) {
  if (!rows.length) return <Alert severity="info">No records were returned for this section yet.</Alert>;
  const columns = Object.keys(rows[0]).filter(key => !['createdAt'].includes(key)).slice(0, 8);
  return <Box sx={{ overflowX: 'auto' }}>
    <Box component="table" sx={{ width: '100%', borderCollapse: 'collapse', minWidth: 520 }}>
      <Box component="thead"><Box component="tr">{columns.map(key => <Box component="th" key={key} sx={{ textAlign: 'left', p: 1.2, borderBottom: '1px solid #E7ECF3', color: 'text.secondary', fontSize: 11, whiteSpace: 'nowrap', bgcolor: '#F7F9FC', fontWeight: 800 }}>{titleCase(key)}</Box>)}</Box></Box>
      <Box component="tbody">{rows.map((row, index) => <Box component="tr" key={String(row.id ?? row.transactionId ?? row.batchId ?? index)}>{columns.map(key => <Box component="td" key={key} sx={{ p: 1.2, borderBottom: '1px solid #EEF1F5', fontSize: 12, verticalAlign: 'middle', maxWidth: 300, overflowWrap: 'anywhere', color: 'text.primary' }}>{display(row[key])}</Box>)}</Box>)}</Box>
    </Box>
  </Box>;
}
