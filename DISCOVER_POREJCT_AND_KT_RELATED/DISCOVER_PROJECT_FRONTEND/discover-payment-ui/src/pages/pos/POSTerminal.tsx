import { useEffect, useMemo, useState } from 'react';
import {
  Alert, Box, Button, Card, CardContent, Chip, Dialog, DialogActions,
  DialogContent, DialogTitle, Divider, Grid, IconButton, Paper, Snackbar,
  Stack, TextField, Typography,
} from '@mui/material';
import AddRoundedIcon from '@mui/icons-material/AddRounded';
import RemoveRoundedIcon from '@mui/icons-material/RemoveRounded';
import DeleteOutlineRoundedIcon from '@mui/icons-material/DeleteOutlineRounded';
import CreditCardRoundedIcon from '@mui/icons-material/CreditCardRounded';
import PaymentsRoundedIcon from '@mui/icons-material/PaymentsRounded';
import ReceiptLongRoundedIcon from '@mui/icons-material/ReceiptLongRounded';
import PointOfSaleRoundedIcon from '@mui/icons-material/PointOfSaleRounded';
import SearchRoundedIcon from '@mui/icons-material/SearchRounded';
import {
  api, capturePayment, createCardPayment, createCashSale, errorMessage,
  getActiveShift, getPaymentHistory, login, setAccessToken,
} from '../../services/posApi';
import type { CashSale, LoginResponse, PosPayment, PosShift } from '../../services/posApi';

type Product = { id: number; name: string; category: string; price: number; sku: string; color: string };
type CartLine = { product: Product; quantity: number };
type Receipt = { id: string; amount: number; method: 'CARD' | 'CASH'; status: string; time: string; detail: string };
const products: Product[] = [
  { id: 1, name: 'Wireless Headphones', category: 'Electronics', price: 2499, sku: 'EL-1001', color: '#E9F0FF' },
  { id: 2, name: 'Bluetooth Speaker', category: 'Electronics', price: 1899, sku: 'EL-1002', color: '#EAF7F1' },
  { id: 3, name: 'USB-C Charger', category: 'Accessories', price: 799, sku: 'AC-2001', color: '#FFF2E8' },
  { id: 4, name: 'Travel Backpack', category: 'Lifestyle', price: 1599, sku: 'LF-3001', color: '#F3EDFF' },
  { id: 5, name: 'Smart Watch', category: 'Electronics', price: 4299, sku: 'EL-1003', color: '#E8F6FA' },
  { id: 6, name: 'Water Bottle', category: 'Lifestyle', price: 499, sku: 'LF-3002', color: '#FFF0F2' },
  { id: 7, name: 'Phone Case', category: 'Accessories', price: 399, sku: 'AC-2002', color: '#F1F3F7' },
  { id: 8, name: 'Desk Lamp', category: 'Lifestyle', price: 1199, sku: 'LF-3003', color: '#FFF7DF' },
];
const money = (n: number) => n.toLocaleString('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 });
const ref = (prefix: string) => `${prefix}-${Date.now()}-${Math.floor(Math.random() * 1000)}`;

export default function POSTerminal() {
  const [cart, setCart] = useState<CartLine[]>([]);
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('All');
  const [cashReceived, setCashReceived] = useState('');
  const [cardToken, setCardToken] = useState('');
  const [loginUser, setLoginUser] = useState('');
  const [loginPassword, setLoginPassword] = useState('');
  const [user, setUser] = useState<LoginResponse | null>(null);
  const [shift, setShift] = useState<PosShift | null>(null);
  const [payments, setPayments] = useState<PosPayment[]>([]);
  const [cashSales, setCashSales] = useState<CashSale[]>([]);
  const [receipt, setReceipt] = useState<Receipt | null>(null);
  const [snack, setSnack] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const subtotal = useMemo(() => cart.reduce((sum, line) => sum + line.product.price * line.quantity, 0), [cart]);
  // This 18% is retained from the original demo UI. Confirm the tax rule with the backend/business configuration before production use.
  const tax = Math.round(subtotal * 18) / 100;
  const total = Math.round((subtotal + tax) * 100) / 100;
  const filtered = products.filter(p => (category === 'All' || p.category === category) && `${p.name} ${p.sku}`.toLowerCase().includes(search.toLowerCase()));

  async function refreshBackend() {
    setError('');
    try {
      const active = await getActiveShift();
      setShift(active);
      const history = await getPaymentHistory();
      setPayments(history);
    } catch (e) {
      setError(errorMessage(e));
    }
  }

  useEffect(() => {
    const token = sessionStorage.getItem('discover_access_token');
    if (token) {
      void api.get<LoginResponse>('/api/auth/me')
        .then(({ data }) => {
          setUser({ tokenType: 'Bearer', accessToken: token, expiresInSeconds: 0, userId: data.userId, username: data.username, email: data.email, role: data.role });
          void refreshBackend();
        })
        .catch(() => { setAccessToken(null); setUser(null); });
    }
  }, []);

  const add = (product: Product) => setCart(current => {
    const found = current.find(line => line.product.id === product.id);
    return found ? current.map(line => line.product.id === product.id ? { ...line, quantity: line.quantity + 1 } : line) : [...current, { product, quantity: 1 }];
  });
  const changeQty = (id: number, delta: number) => setCart(current => current.map(line => line.product.id === id ? { ...line, quantity: line.quantity + delta } : line).filter(line => line.quantity > 0));
  const clearCart = () => { setCart([]); setCashReceived(''); };

  async function handleLogin() {
    setBusy(true); setError('');
    try {
      const result = await login(loginUser.trim(), loginPassword);
      if (result.role !== 'MERCHANT' && result.role !== 'ADMIN') throw new Error(`POS access requires MERCHANT or ADMIN role. Received ${result.role}.`);
      setUser(result); setLoginPassword('');
      await refreshBackend();
      setSnack(`Signed in as ${result.username}`);
    } catch (e) { setError(errorMessage(e)); }
    finally { setBusy(false); }
  }

  async function handleCardPayment() {
    if (!shift) { setError('No active POS shift was returned by the backend.'); return; }
    if (!cardToken.trim()) { setError('Enter a simulator card token. A last-four display value is not a backend card token.'); return; }
    setBusy(true); setError('');
    try {
      const result = await createCardPayment({
        transactionReference: ref('WEB-POS'), terminalCode: shift.terminalCode,
        cardToken: cardToken.trim(), amount: total, currencyCode: shift.currencyCode,
      });
      const sale: Receipt = { id: String(result.posPaymentId), amount: Number(result.amount), method: 'CARD', status: result.status, time: result.createdAt, detail: result.message || result.transactionReference };
      setReceipt(sale);
      const history = await getPaymentHistory(); setPayments(history);
      if (result.status === 'AUTHORIZED') setSnack('Authorization approved. Capture is a separate backend operation.');
      else setSnack(`Backend response: ${result.status}`);
      if (result.status === 'AUTHORIZED' || result.status === 'CAPTURED') clearCart();
    } catch (e) { setError(errorMessage(e)); }
    finally { setBusy(false); }
  }

  async function handleCashSale() {
    if (!shift) { setError('No active POS shift was returned by the backend.'); return; }
    if (Number(cashReceived) < total) { setError('Cash received must be at least the total amount.'); return; }
    setBusy(true); setError('');
    try {
      const result = await createCashSale({
        transactionReference: ref('WEB-CASH'), terminalCode: shift.terminalCode,
        saleAmount: total, amountTendered: Number(cashReceived), currencyCode: shift.currencyCode,
      });
      setCashSales(current => [result, ...current]);
      setReceipt({ id: String(result.cashSaleId), amount: Number(result.saleAmount), method: 'CASH', status: result.status, time: result.createdAt, detail: `Tendered ${money(Number(result.amountTendered))}; change ${money(Number(result.changeDue))}` });
      await refreshBackend();
      clearCart();
    } catch (e) { setError(errorMessage(e)); }
    finally { setBusy(false); }
  }

  async function handleCapture(payment: PosPayment) {
    setBusy(true); setError('');
    try { await capturePayment(payment.posPaymentId); await refreshBackend(); setSnack(`Payment ${payment.posPaymentId} captured.`); }
    catch (e) { setError(errorMessage(e)); }
    finally { setBusy(false); }
  }

  function logout() {
    setAccessToken(null); setUser(null); setShift(null); setPayments([]); setCashSales([]);
    setSnack('Signed out.'); 
  }

  if (!user) return <Card sx={{ maxWidth: 560, mx: 'auto', mt: 4 }}><CardContent>
    <Typography variant="h4" sx={{ mb: 1 }}>POS merchant sign-in</Typography>
    <Typography color="text.secondary" sx={{ mb: 2 }}>Sign in with an existing backend MERCHANT account. Your password is sent only to your local Spring Boot API.</Typography>
    {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
    <Stack spacing={2}>
      <TextField label="Username" value={loginUser} onChange={e => setLoginUser(e.target.value)} autoComplete="username" />
      <TextField label="Password" type="password" value={loginPassword} onChange={e => setLoginPassword(e.target.value)} autoComplete="current-password" />
      <Button variant="contained" disabled={busy || !loginUser.trim() || !loginPassword} onClick={handleLogin}>{busy ? 'Signing in…' : 'Sign in to POS'}</Button>
    </Stack>
  </CardContent></Card>;

  return <Stack spacing={2.5}>
    <Stack direction={{ xs: 'column', md: 'row' }} justifyContent="space-between" alignItems={{ md: 'center' }} spacing={1}>
      <Box><Typography variant="h4">POS Terminal</Typography><Typography color="text.secondary" sx={{ mt: .5 }}>Backend-connected checkout · {shift?.merchantCode || 'Merchant'} · {shift?.terminalCode || 'Terminal'}</Typography></Box>
      <Stack direction="row" spacing={1} alignItems="center" flexWrap="wrap"><Chip color={shift?.status === 'OPEN' ? 'success' : 'warning'} label={shift?.status || 'No active shift'} /><Button size="small" variant="outlined" onClick={refreshBackend} disabled={busy}>Refresh backend</Button><Button size="small" color="inherit" onClick={logout}>Sign out</Button></Stack>
    </Stack>
    <Alert severity="info">Backend-connected training simulator. Card authorization and cash sales are sent to your local Spring Boot application. The product catalogue and 18% tax calculation remain sample frontend data in this integration build.</Alert>
    {error && <Alert severity="error" onClose={() => setError('')}>{error}</Alert>}
    {shift && <Alert severity="success">Shift #{shift.shiftId} · {shift.username} · Opening cash {money(Number(shift.openingCash))} · Expected closing cash {money(Number(shift.expectedClosingCash))}</Alert>}
    {!shift && <Alert severity="warning">No active shift loaded. Refresh or open a shift through the existing shift workflow before cash sales.</Alert>}
    <Grid container spacing={2}>
      <Grid size={{ xs: 12, lg: 7 }}>
        <Card><CardContent>
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} justifyContent="space-between" sx={{ mb: 2 }}>
            <Typography variant="h6">Product catalogue <Chip size="small" label="sample catalogue" /></Typography>
            <TextField size="small" placeholder="Search products or SKU" value={search} onChange={e => setSearch(e.target.value)} InputProps={{ startAdornment: <SearchRoundedIcon fontSize="small" sx={{ mr: 1, color: 'text.secondary' }} /> }} sx={{ minWidth: { sm: 240 } }} />
          </Stack>
          <Stack direction="row" spacing={1} flexWrap="wrap" useFlexGap sx={{ mb: 2 }}>{['All', 'Electronics', 'Accessories', 'Lifestyle'].map(c => <Chip key={c} label={c} clickable color={category === c ? 'primary' : 'default'} variant={category === c ? 'filled' : 'outlined'} onClick={() => setCategory(c)} />)}</Stack>
          <Grid container spacing={1.5}>{filtered.map(p => <Grid key={p.id} size={{ xs: 6, sm: 4 }}><Paper variant="outlined" sx={{ p: 1.5, height: '100%' }}><Box sx={{ height: 74, borderRadius: 2, bgcolor: p.color, display: 'grid', placeItems: 'center', mb: 1 }}><PointOfSaleRoundedIcon sx={{ fontSize: 34, color: 'primary.main' }} /></Box><Typography fontWeight={750} fontSize={13}>{p.name}</Typography><Typography color="text.secondary" variant="caption">{p.sku}</Typography><Stack direction="row" alignItems="center" justifyContent="space-between" sx={{ mt: 1 }}><Typography fontWeight={800}>{money(p.price)}</Typography><IconButton size="small" color="primary" onClick={() => add(p)} aria-label={`Add ${p.name}`}><AddRoundedIcon /></IconButton></Stack></Paper></Grid>)}</Grid>
          {!filtered.length && <Typography color="text.secondary" sx={{ py: 4, textAlign: 'center' }}>No products match your search.</Typography>}
        </CardContent></Card>
      </Grid>
      <Grid size={{ xs: 12, lg: 5 }}>
        <Card><CardContent>
          <Stack direction="row" justifyContent="space-between" alignItems="center"><Typography variant="h6">Current sale</Typography><Button size="small" onClick={clearCart}>Clear</Button></Stack>
          <Typography color="text.secondary" variant="caption">Cart · {cart.reduce((n, line) => n + line.quantity, 0)} item(s)</Typography><Divider sx={{ my: 1.5 }} />
          {cart.length === 0 ? <Box sx={{ py: 4, textAlign: 'center' }}><ReceiptLongRoundedIcon sx={{ fontSize: 42, color: 'text.disabled' }} /><Typography fontWeight={700} sx={{ mt: 1 }}>Your cart is empty</Typography><Typography variant="body2" color="text.secondary">Select products to begin checkout.</Typography></Box> : <Stack spacing={1.5}>{cart.map(line => <Stack key={line.product.id} direction="row" alignItems="center" spacing={1}><Box sx={{ flex: 1, minWidth: 0 }}><Typography fontWeight={700} fontSize={13}>{line.product.name}</Typography><Typography variant="caption" color="text.secondary">{money(line.product.price)} each</Typography></Box><IconButton size="small" onClick={() => changeQty(line.product.id, -1)}><RemoveRoundedIcon /></IconButton><Typography fontWeight={700}>{line.quantity}</Typography><IconButton size="small" onClick={() => changeQty(line.product.id, 1)}><AddRoundedIcon /></IconButton><Typography width={86} textAlign="right" fontWeight={700}>{money(line.product.price * line.quantity)}</Typography><IconButton size="small" color="error" onClick={() => changeQty(line.product.id, -line.quantity)}><DeleteOutlineRoundedIcon /></IconButton></Stack>)}</Stack>}
          <Divider sx={{ my: 1.5 }} />
          <Stack spacing={.8}><Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Subtotal</Typography><Typography>{money(subtotal)}</Typography></Stack><Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Tax (18% sample)</Typography><Typography>{money(tax)}</Typography></Stack><Divider /><Stack direction="row" justifyContent="space-between"><Typography fontWeight={800}>Total due</Typography><Typography variant="h5" fontWeight={850} color="primary.main">{money(total)}</Typography></Stack></Stack>
          <Divider sx={{ my: 2 }} />
          <Typography fontWeight={800} sx={{ mb: 1 }}>Backend card token</Typography>
          <TextField fullWidth size="small" label="Card token" value={cardToken} onChange={e => setCardToken(e.target.value)} helperText="Enter a valid simulator card token from your backend test data. The old last-four field is not a card token." sx={{ mb: 1.5 }} />
          <Button fullWidth variant="contained" size="large" startIcon={<CreditCardRoundedIcon />} disabled={!cart.length || busy || !shift || !cardToken.trim()} onClick={handleCardPayment} sx={{ mb: 1 }}>Authorize card · {money(total)}</Button>
          <TextField fullWidth size="small" label="Cash received (₹)" type="number" value={cashReceived} onChange={e => setCashReceived(e.target.value)} sx={{ mb: 1 }} />
          <Button fullWidth variant="outlined" size="large" color="success" startIcon={<PaymentsRoundedIcon />} disabled={!cart.length || busy || !shift} onClick={handleCashSale}>Create backend cash sale</Button>
        </CardContent></Card>
      </Grid>
    </Grid>
    <Card><CardContent>
      <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 1.5 }}><Typography variant="h6">Backend card transactions</Typography><Chip size="small" label={`${payments.length} records`} /></Stack>
      {payments.length === 0 ? <Typography color="text.secondary" variant="body2">No card transactions returned by the backend.</Typography> : <Stack divider={<Divider flexItem />} spacing={1.2}>{payments.map(p => <Stack key={p.posPaymentId} direction={{ xs: 'column', sm: 'row' }} spacing={1} alignItems={{ sm: 'center' }}><Box sx={{ flex: 1 }}><Typography fontWeight={750}>{p.transactionReference} · #{p.posPaymentId}</Typography><Typography variant="caption" color="text.secondary">{p.createdAt} · {p.terminalCode}</Typography></Box><Typography fontWeight={800}>{money(Number(p.amount))}</Typography><Chip size="small" label={p.status} color={p.status === 'AUTHORIZED' || p.status === 'CAPTURED' ? 'success' : p.status === 'DECLINED' ? 'error' : 'default'} />{p.status === 'AUTHORIZED' && <Button size="small" disabled={busy} onClick={() => handleCapture(p)}>Capture</Button>}</Stack>)}</Stack>}
      {cashSales.length > 0 && <><Divider sx={{ my: 2 }}/><Typography variant="subtitle1">Cash sales created this session</Typography>{cashSales.map(c => <Typography key={c.cashSaleId} variant="body2">{c.transactionReference} · {money(Number(c.saleAmount))} · Change {money(Number(c.changeDue))} · {c.status}</Typography>)}</>}
    </CardContent></Card>
    <Dialog open={Boolean(receipt)} onClose={() => setReceipt(null)} fullWidth maxWidth="xs"><DialogTitle>Backend payment receipt</DialogTitle><DialogContent dividers>{receipt && <Stack spacing={1.2}><Typography variant="h5" fontWeight={850} textAlign="center">{receipt.status}</Typography><Typography textAlign="center" color="text.secondary">Discover Payment Simulator</Typography><Divider/><Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Backend ID</Typography><Typography fontWeight={700}>{receipt.id}</Typography></Stack><Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Date</Typography><Typography>{receipt.time}</Typography></Stack><Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Payment</Typography><Typography>{receipt.method}</Typography></Stack><Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Amount</Typography><Typography fontWeight={850}>{money(receipt.amount)}</Typography></Stack><Typography variant="caption" color="text.secondary">{receipt.detail}</Typography><Alert severity="info">This receipt reflects the response returned by your local Spring Boot backend.</Alert></Stack>}</DialogContent><DialogActions><Button onClick={() => window.print()} startIcon={<ReceiptLongRoundedIcon />}>Print</Button><Button variant="contained" onClick={() => setReceipt(null)}>Done</Button></DialogActions></Dialog>
    <Snackbar open={Boolean(snack)} autoHideDuration={3500} onClose={() => setSnack('')} message={snack}/>
  </Stack>;
}
