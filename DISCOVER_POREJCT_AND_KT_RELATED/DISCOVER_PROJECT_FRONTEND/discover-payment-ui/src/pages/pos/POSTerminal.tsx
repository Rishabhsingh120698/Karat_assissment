import { useEffect, useMemo, useState } from 'react';
import {
  Alert, Box, Button, Card, CardContent, Chip, Dialog, DialogActions, MenuItem,
  DialogContent, DialogTitle, Divider, Grid, IconButton, Paper, Snackbar,
  Stack, TextField, Typography,
} from '@mui/material';
import AddRoundedIcon from '@mui/icons-material/AddRounded';
import RemoveRoundedIcon from '@mui/icons-material/RemoveRounded';
import DeleteOutlineRoundedIcon from '@mui/icons-material/DeleteOutlineRounded';
import CreditCardRoundedIcon from '@mui/icons-material/CreditCardRounded';
import PaymentsRoundedIcon from '@mui/icons-material/PaymentsRounded';
import ReceiptLongRoundedIcon from '@mui/icons-material/ReceiptLongRounded';
import SearchRoundedIcon from '@mui/icons-material/SearchRounded';
import {
  api, capturePayment, createCardPayment, createCashSale, checkRefundEligibility, createRefund, errorMessage,
  getActiveShift, getMerchantPosTerminals, getPaymentHistory, login, setAccessToken,
} from '../../services/posApi';
import type { CashSale, LoginResponse, MerchantPosTerminal, PosPayment, PosShift } from '../../services/posApi';

type Product = { id: number; name: string; category: string; price: number; sku: string; color: string; image: string };
type CartLine = { product: Product; quantity: number };
type Receipt = { id: string; amount: number; method: 'CARD' | 'CASH'; status: string; time: string; detail: string };
const products: Product[] = [
  { id: 1, name: 'Smart POS Terminal', category: 'Terminals', price: 12999, sku: 'HW-1001', color: '#E9F0FF', image: '/images/products/pos-terminal.png' },
  { id: 2, name: 'POS Touchscreen Station', category: 'Terminals', price: 24999, sku: 'HW-1002', color: '#EAF7F1', image: '/images/products/pos-touchscreen.png' },
  { id: 3, name: 'Thermal Receipt Printer', category: 'Printers', price: 5499, sku: 'PR-2001', color: '#FFF2E8', image: '/images/products/receipt-printer.png' },
  { id: 4, name: 'Barcode Scanner', category: 'Readers', price: 3299, sku: 'RD-3001', color: '#F3EDFF', image: '/images/products/barcode-scanner.png' },
  { id: 5, name: 'Contactless Card Reader', category: 'Readers', price: 4299, sku: 'RD-3002', color: '#E8F6FA', image: '/images/products/contactless-reader.png' },
  { id: 6, name: 'Compact Receipt Printer', category: 'Printers', price: 3899, sku: 'PR-2002', color: '#FFF0F2', image: '/images/products/mini-printer.png' },
  { id: 7, name: 'POS Cash Drawer', category: 'Accessories', price: 2799, sku: 'AC-4001', color: '#F1F3F7', image: '/images/products/cash-drawer.png' },
  { id: 8, name: 'Payment Card Starter Set', category: 'Accessories', price: 499, sku: 'AC-4002', color: '#FFF7DF', image: '/images/products/payment-cards.png' },
];

// First merchant-specific catalogue milestone. The profile is fetched from the
// authenticated backend; no username or merchant ID is hardcoded here.
const restaurantProducts: Product[] = [
  { id: 101, name: 'Classic Margherita Pizza', category: 'Pizza', price: 299, sku: 'RST-PZ-001', color: '#FFF0E4', image: 'https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=720&auto=format&fit=crop&q=85' },
  { id: 102, name: 'Farmhouse Pizza', category: 'Pizza', price: 399, sku: 'RST-PZ-002', color: '#F5EBDD', image: 'https://images.unsplash.com/photo-1513104890138-7c749659a591?w=720&auto=format&fit=crop&q=85' },
  { id: 103, name: 'Veg Burger', category: 'Burgers', price: 189, sku: 'RST-BG-001', color: '#FBE9D8', image: 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=720&auto=format&fit=crop&q=85' },
  { id: 104, name: 'Paneer Wrap', category: 'Snacks', price: 169, sku: 'RST-SN-001', color: '#F4E9D5', image: 'https://images.unsplash.com/photo-1626700051175-6818013e1d4?w=720&auto=format&fit=crop&q=85' },
  { id: 105, name: 'Pasta Alfredo', category: 'Main Course', price: 279, sku: 'RST-MC-001', color: '#F6EBD9', image: 'https://images.unsplash.com/photo-1473093295043-cdd812d0e601?w=720&auto=format&fit=crop&q=85' },
  { id: 106, name: 'French Fries', category: 'Sides', price: 119, sku: 'RST-SD-001', color: '#FFF1D4', image: 'https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=720&auto=format&fit=crop&q=85' },
  { id: 107, name: 'Chocolate Brownie', category: 'Desserts', price: 149, sku: 'RST-DE-001', color: '#F3E4DA', image: 'https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=720&auto=format&fit=crop&q=85' },
  { id: 108, name: 'Fresh Lime Soda', category: 'Beverages', price: 99, sku: 'RST-BV-001', color: '#E8F2D9', image: 'https://images.unsplash.com/photo-1513558161293-cfad765edfd4?w=720&auto=format&fit=crop&q=85' },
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
  const [merchantProfile, setMerchantProfile] = useState<{ merchantId: number; merchantCode: string; displayName: string; mcc: string } | null>(null);
  const [shift, setShift] = useState<PosShift | null>(null);
  const [merchantTerminals, setMerchantTerminals] = useState<MerchantPosTerminal[]>([]);
  const [payments, setPayments] = useState<PosPayment[]>([]);
  const [cashSales, setCashSales] = useState<CashSale[]>([]);
  const [receipt, setReceipt] = useState<Receipt | null>(null);
  const [snack, setSnack] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [shiftDialog, setShiftDialog] = useState(false);
  const [closeShiftDialog, setCloseShiftDialog] = useState(false);
  const [terminalCodeInput, setTerminalCodeInput] = useState('');
  const [openingCashInput, setOpeningCashInput] = useState('500');
  const [shiftNote, setShiftNote] = useState('');
  const [declaredCashInput, setDeclaredCashInput] = useState('');
  const [refundPayment, setRefundPayment] = useState<PosPayment | null>(null);
  const [refundAmount, setRefundAmount] = useState('');
  const [refundReason, setRefundReason] = useState('Customer return');
  const [refundEligibility, setRefundEligibility] = useState<any>(null);
  const subtotal = useMemo(() => cart.reduce((sum, line) => sum + line.product.price * line.quantity, 0), [cart]);
  // This 18% is retained from the original demo UI. Confirm the tax rule with the backend/business configuration before production use.
  const tax = Math.round(subtotal * 18) / 100;
  const total = Math.round((subtotal + tax) * 100) / 100;
  const isRestaurant = merchantProfile?.mcc === '5812';
  const catalogue = isRestaurant ? restaurantProducts : products;
  const categories = ['All', ...Array.from(new Set(catalogue.map(p => p.category)))];
  const filtered = catalogue.filter(p => (category === 'All' || p.category === category) && `${p.name} ${p.sku}`.toLowerCase().includes(search.toLowerCase()));

  async function refreshMerchantTerminals() {
    try {
      const terminals = await getMerchantPosTerminals();
      setMerchantTerminals(terminals);
      setTerminalCodeInput(current => current && terminals.some(t => t.terminalCode === current) ? current : (terminals[0]?.terminalCode || ''));
    } catch (e) {
      setMerchantTerminals([]);
      setTerminalCodeInput('');
      setError(errorMessage(e));
    }
  }

  async function refreshBackend() {
    setError('');
    if (sessionStorage.getItem('discover_access_token')) void refreshMerchantTerminals();
    try { const active = await getActiveShift(); setShift(active); }
    catch (e: any) { setShift(null); if (e?.response?.status !== 404) setError(`Active shift: ${errorMessage(e)}`); }
    try { const history = await getPaymentHistory(); setPayments(history); }
    catch (e) { setError(old => old ? `${old} · Transaction history: ${errorMessage(e)}` : errorMessage(e)); }
  }

  useEffect(() => {
    const token = sessionStorage.getItem('discover_access_token');
    if (token) {
      void api.get<LoginResponse>('/api/auth/me')
        .then(({ data }) => {
          setUser({ tokenType: 'Bearer', accessToken: token, expiresInSeconds: 0, userId: data.userId, username: data.username, email: data.email, role: data.role });
          void refreshBackend();
          void api.get('/api/merchant-portal/profile').then(({ data }) => { setMerchantProfile(data); void refreshMerchantTerminals(); }).catch(() => { setMerchantProfile(null); setMerchantTerminals([]); });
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
      try { const { data } = await api.get('/api/merchant-portal/profile'); setMerchantProfile(data); await refreshMerchantTerminals(); } catch { setMerchantProfile(null); setMerchantTerminals([]); }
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

  async function openShift() {
    if (!terminalCodeInput) { setError('No active POS terminal is assigned to this merchant. Provision a terminal under one of the merchant stores first.'); return; }
    setBusy(true); setError('');
    try { const { data } = await api.post<PosShift>('/api/pos/shifts/open', { terminalCode: terminalCodeInput.trim(), openingCash: Number(openingCashInput), currencyCode: 'INR', openingNote: shiftNote }); setShift(data); setShiftDialog(false); setSnack(`Shift #${data.shiftId} opened.`); }
    catch (e) { setError(errorMessage(e)); } finally { setBusy(false); }
  }

  async function closeShift() {
    if (!shift) return; setBusy(true); setError('');
    try { const { data } = await api.post<PosShift>(`/api/pos/shifts/${shift.shiftId}/close`, { declaredClosingCash: Number(declaredCashInput || shift.expectedClosingCash || 0), closingNote: shiftNote }); setShift(data); setCloseShiftDialog(false); setSnack(`Shift #${data.shiftId} closed.`); }
    catch (e) { setError(errorMessage(e)); } finally { setBusy(false); }
  }

  async function beginRefund(payment: PosPayment) {
    setBusy(true); setError('');
    try { const eligibility = await checkRefundEligibility(payment.posPaymentId); setRefundEligibility(eligibility); setRefundPayment(payment); setRefundAmount(String(payment.amount)); }
    catch (e) { setError(errorMessage(e)); } finally { setBusy(false); }
  }

  async function submitRefund() {
    if (!refundPayment) return; setBusy(true); setError('');
    try { const response = await createRefund(refundPayment.posPaymentId, Number(refundAmount), refundReason); setSnack('Refund request submitted to backend.'); setResultForRefund(response); setRefundPayment(null); await refreshBackend(); }
    catch (e) { setError(errorMessage(e)); } finally { setBusy(false); }
  }

  function setResultForRefund(_response: unknown) { setSnack('Refund response received. Check the transaction history and backend refund records.'); }

  async function handleCapture(payment: PosPayment) {
    setBusy(true); setError('');
    try { await capturePayment(payment.posPaymentId); await refreshBackend(); setSnack(`Payment ${payment.posPaymentId} captured.`); }
    catch (e) { setError(errorMessage(e)); }
    finally { setBusy(false); }
  }

  function logout() {
    setAccessToken(null); setUser(null); setMerchantProfile(null); setShift(null); setPayments([]); setCashSales([]);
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
    <Box className={isRestaurant ? "pos-photo-banner restaurant-pos-hero" : "pos-photo-banner"}><Box><Typography className="eyebrow">{isRestaurant ? 'RESTAURANT CHECKOUT · FOOD & BEVERAGES' : 'MERCHANT CHECKOUT · PAYMENT HARDWARE'}</Typography><Typography variant="h5" fontWeight={900} color="white">{isRestaurant ? 'A better way to serve every order' : 'Fast, simple and secure checkout'}</Typography><Typography color="rgba(255,255,255,.78)" fontSize={12}>{merchantProfile?.displayName || 'Your merchant'} · Local payment training terminal</Typography></Box></Box>
    {!isRestaurant && <Paper variant="outlined" sx={{overflow:"hidden",borderRadius:3}}><Box component="img" src="/images/payment-hardware-showcase.png" alt="Retail payment terminal, POS touchscreen, receipt printer and card reader hardware" sx={{display:"block",width:"100%",maxHeight:230,objectFit:"cover",objectPosition:"center 55%"}}/><Box sx={{px:2,py:1.2,display:"flex",alignItems:"center",justifyContent:"space-between",gap:1,flexWrap:"wrap"}}><Typography fontWeight={850} fontSize={13}>Retail checkout equipment</Typography><Typography color="text.secondary" fontSize={11}>Illustrative POS hardware · Local simulator catalogue</Typography></Box></Paper>}
    <Stack direction={{ xs: 'column', md: 'row' }} justifyContent="space-between" alignItems={{ md: 'center' }} spacing={1}>
      <Box><Typography variant="h4">POS Terminal</Typography><Typography color="text.secondary" sx={{ mt: .5 }}>Backend-connected checkout · {merchantProfile?.displayName || shift?.merchantCode || 'Merchant'} · {shift?.terminalCode || 'Terminal'}</Typography></Box>
      <Stack direction="row" spacing={1} alignItems="center" flexWrap="wrap"><Chip color={shift?.status === 'OPEN' ? 'success' : 'warning'} label={shift?.status || 'No active shift'} /><Button size="small" variant="outlined" onClick={refreshBackend} disabled={busy}>Refresh backend</Button>{shift ? <Button size="small" color="warning" variant="contained" onClick={()=>{setDeclaredCashInput(String(shift.expectedClosingCash||0));setCloseShiftDialog(true);}}>Close shift</Button> : <Button size="small" variant="contained" onClick={()=>setShiftDialog(true)}>Open shift</Button>}<Button size="small" color="inherit" onClick={logout}>Sign out</Button></Stack>
    </Stack>
    <Alert severity="info">Backend-connected training simulator. Card authorization and cash sales are sent to your local Spring Boot application. {isRestaurant ? 'Restaurant menu items are currently a sample frontend catalogue; tax remains an 18% demonstration value.' : 'The hardware catalogue and 18% tax calculation are sample frontend data.'}</Alert>
    {error && <Alert severity="error" onClose={() => setError('')}>{error}</Alert>}
    {shift && <Alert severity="success">Shift #{shift.shiftId} · {shift.username} · Opening cash {money(Number(shift.openingCash))} · Expected closing cash {money(Number(shift.expectedClosingCash))}</Alert>}
    {!shift && <Alert severity="warning">No active shift loaded. Refresh or open a shift through the existing shift workflow before cash sales.</Alert>}
    <Grid container spacing={2}>
      <Grid size={{ xs: 12, lg: 7 }}>
        <Card><CardContent>
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} justifyContent="space-between" sx={{ mb: 2 }}>
            <Typography variant="h6">{isRestaurant ? 'Restaurant menu' : 'Payment hardware & accessories'} <Chip size="small" label={isRestaurant ? 'restaurant demo menu' : 'demo catalogue'} /></Typography>
            <TextField size="small" placeholder="Search products or SKU" value={search} onChange={e => setSearch(e.target.value)} slotProps={{ input: { startAdornment: <SearchRoundedIcon fontSize="small" sx={{ mr: 1, color: 'text.secondary' }} /> } }} sx={{ minWidth: { sm: 240 } }} />
          </Stack>
          <Stack direction="row" spacing={1} flexWrap="wrap" useFlexGap sx={{ mb: 2 }}>{categories.map(c => <Chip key={c} label={c} clickable color={category === c ? 'primary' : 'default'} variant={category === c ? 'filled' : 'outlined'} onClick={() => setCategory(c)} />)}</Stack>
          <Grid container spacing={1.5}>{filtered.map(p => <Grid key={p.id} size={{ xs: 6, sm: 4 }}><Paper variant="outlined" sx={{ p: 1.5, height: '100%' }}><Box component="img" src={p.image} alt={p.name} loading="lazy" sx={{height:112,width:"100%",objectFit:"cover",borderRadius:2,bgcolor:p.color,mb:1}} /><Typography fontWeight={750} fontSize={13}>{p.name}</Typography><Typography color="text.secondary" variant="caption">{p.category} · {p.sku}</Typography><Stack direction="row" alignItems="center" justifyContent="space-between" sx={{ mt: 1 }}><Typography fontWeight={800}>{money(p.price)}</Typography><IconButton size="small" color="primary" onClick={() => add(p)} aria-label={`Add ${p.name}`}><AddRoundedIcon /></IconButton></Stack></Paper></Grid>)}</Grid>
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
      {payments.length === 0 ? <Typography color="text.secondary" variant="body2">No card transactions returned by the backend.</Typography> : <Stack divider={<Divider flexItem />} spacing={1.2}>{payments.map(p => <Stack key={p.posPaymentId} direction={{ xs: 'column', sm: 'row' }} spacing={1} alignItems={{ sm: 'center' }}><Box sx={{ flex: 1 }}><Typography fontWeight={750}>{p.transactionReference} · #{p.posPaymentId}</Typography><Typography variant="caption" color="text.secondary">{p.createdAt} · {p.terminalCode}</Typography></Box><Typography fontWeight={800}>{money(Number(p.amount))}</Typography><Chip size="small" label={p.status} color={p.status === 'AUTHORIZED' || p.status === 'CAPTURED' ? 'success' : p.status === 'DECLINED' ? 'error' : 'default'} />{p.status === 'AUTHORIZED' && <Button size="small" disabled={busy} onClick={() => handleCapture(p)}>Capture</Button>}{(p.status === 'CAPTURED' || p.status === 'SETTLED') && <Button size="small" color="warning" disabled={busy} onClick={() => beginRefund(p)}>Refund</Button>}</Stack>)}</Stack>}
      {cashSales.length > 0 && <><Divider sx={{ my: 2 }}/><Typography variant="subtitle1">Cash sales created this session</Typography>{cashSales.map(c => <Typography key={c.cashSaleId} variant="body2">{c.transactionReference} · {money(Number(c.saleAmount))} · Change {money(Number(c.changeDue))} · {c.status}</Typography>)}</>}
    </CardContent></Card>
    <Dialog open={shiftDialog} onClose={()=>setShiftDialog(false)} fullWidth maxWidth="xs"><DialogTitle>Open POS shift</DialogTitle><DialogContent dividers><Stack spacing={2} sx={{pt:1}}><TextField select label="POS terminal" value={terminalCodeInput} onChange={e=>setTerminalCodeInput(e.target.value)}>{merchantTerminals.map(t=><MenuItem key={t.terminalId} value={t.terminalCode}>{t.terminalName} · {t.terminalCode} · {t.storeName}</MenuItem>)}</TextField><TextField label="Opening cash (INR)" type="number" value={openingCashInput} onChange={e=>setOpeningCashInput(e.target.value)}/><TextField label="Opening note" value={shiftNote} onChange={e=>setShiftNote(e.target.value)}/><Alert severity={merchantTerminals.length ? "info" : "warning"}>{merchantTerminals.length ? "Choose an active terminal assigned to this merchant. The backend verifies its merchant/store ownership." : "No active terminals are assigned to this merchant yet. Ask an administrator to provision a terminal under one of your stores."}</Alert></Stack></DialogContent><DialogActions><Button onClick={()=>setShiftDialog(false)}>Cancel</Button><Button variant="contained" disabled={busy||!terminalCodeInput.trim()||merchantTerminals.length===0} onClick={openShift}>Open shift</Button></DialogActions></Dialog>
    <Dialog open={closeShiftDialog} onClose={()=>setCloseShiftDialog(false)} fullWidth maxWidth="xs"><DialogTitle>Close POS shift</DialogTitle><DialogContent dividers><Stack spacing={2} sx={{pt:1}}><Alert severity="info">Expected closing cash: {money(Number(shift?.expectedClosingCash||0))}</Alert><TextField label="Declared closing cash (INR)" type="number" value={declaredCashInput} onChange={e=>setDeclaredCashInput(e.target.value)}/><TextField label="Closing note" value={shiftNote} onChange={e=>setShiftNote(e.target.value)}/></Stack></DialogContent><DialogActions><Button onClick={()=>setCloseShiftDialog(false)}>Cancel</Button><Button variant="contained" color="warning" disabled={busy} onClick={closeShift}>Confirm close</Button></DialogActions></Dialog>
    <Dialog open={Boolean(refundPayment)} onClose={()=>setRefundPayment(null)} fullWidth maxWidth="xs"><DialogTitle>Refund captured payment</DialogTitle><DialogContent dividers><Stack spacing={2} sx={{pt:1}}><Alert severity="info">{refundEligibility?JSON.stringify(refundEligibility):'Checking refund eligibility…'}</Alert><TextField label="Refund amount" type="number" value={refundAmount} onChange={e=>setRefundAmount(e.target.value)}/><TextField label="Refund reason" value={refundReason} onChange={e=>setRefundReason(e.target.value)}/></Stack></DialogContent><DialogActions><Button onClick={()=>setRefundPayment(null)}>Cancel</Button><Button variant="contained" color="warning" disabled={busy||Number(refundAmount)<=0} onClick={submitRefund}>Submit refund</Button></DialogActions></Dialog>
    <Dialog open={Boolean(receipt)} onClose={() => setReceipt(null)} fullWidth maxWidth="xs"><DialogTitle>Backend payment receipt</DialogTitle><DialogContent dividers>{receipt && <Stack spacing={1.2}><Typography variant="h5" fontWeight={850} textAlign="center">{receipt.status}</Typography><Typography textAlign="center" color="text.secondary">Discover Payment Simulator</Typography><Divider/><Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Backend ID</Typography><Typography fontWeight={700}>{receipt.id}</Typography></Stack><Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Date</Typography><Typography>{receipt.time}</Typography></Stack><Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Payment</Typography><Typography>{receipt.method}</Typography></Stack><Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Amount</Typography><Typography fontWeight={850}>{money(receipt.amount)}</Typography></Stack><Typography variant="caption" color="text.secondary">{receipt.detail}</Typography><Alert severity="info">This receipt reflects the response returned by your local Spring Boot backend.</Alert></Stack>}</DialogContent><DialogActions><Button onClick={() => window.print()} startIcon={<ReceiptLongRoundedIcon />}>Print</Button><Button variant="contained" onClick={() => setReceipt(null)}>Done</Button></DialogActions></Dialog>
    <Snackbar open={Boolean(snack)} autoHideDuration={3500} onClose={() => setSnack('')} message={snack}/>
  </Stack>;
}
