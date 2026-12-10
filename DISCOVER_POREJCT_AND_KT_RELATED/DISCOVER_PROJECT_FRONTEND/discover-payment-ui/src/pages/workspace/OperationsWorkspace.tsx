import { useCallback, useEffect, useMemo, useState } from 'react';
import type { ReactNode } from 'react';
import {
  Alert, Avatar, Box, Button, Chip, CircularProgress, Divider, Grid, MenuItem,
  Paper, Stack, Tab, Tabs, Table, TableBody, TableCell, TableHead, TableRow,
  TextField, Typography, Tooltip
} from '@mui/material';
import {
  Activity, ArrowUpRight, BadgeCheck, CheckCircle2, CircleAlert,
  CreditCard, FileText, Plus, RefreshCw, Search, ShieldCheck, Waypoints, Workflow, Router
} from 'lucide-react';
import { api, errorMessage } from '../../services/posApi';

type Kind = 'acquirer' | 'network' | 'issuer' | 'admin';
type Field = { key: string; label?: string; type?: string; options?: string[]; required?: boolean; helper?: string };
type TabDef = { label: string; endpoint: string; method?: 'GET' | 'POST'; description: string; action?: string; fields?: Field[]; mode?: 'iso' | 'gateway' | 'auth' | 'reconcile' | 'detail' | 'de-reference' | 'review-actions' | 'dispute-actions' | 'settlement-complete' | 'merchant-mappings' };
const F = (key: string, type = 'text', label?: string, helper?: string): Field => ({ key, type, label, helper });
const configs: Record<Kind, { eyebrow: string; title: string; subtitle: string; accent: string; image: string; tabs: TabDef[] }> = {
  acquirer: {
    eyebrow: 'ACQUIRING · ROUTING · ACCEPTANCE', title: 'Acquirer & Gateway', accent: '#E87942', image: '/images/payment-hardware-showcase.png',
    subtitle: 'Manage merchant acceptance, acquiring partners, payment networks and gateway decisions from one operational workspace.',
    tabs: [
      { label: 'Merchants', endpoint: '/api/merchants', description: 'Merchant onboarding records returned by the Spring Boot service.', action: 'Onboard merchant', fields: [F('merchantCode'),F('legalName'),F('displayName'),F('mcc','text','MCC','Four-digit merchant category code')] },
      { label: 'Stores', endpoint: '/api/merchants/{merchantId}/stores', description: 'Stores attached to a merchant. Enter the merchant database ID to load or create stores.', action: 'Create store', fields: [F('storeCode'),F('storeName'),F('addressLine'),F('city'),F('state'),F('countryCode')] },
      { label: 'POS terminals', endpoint: '/api/stores/{storeId}/terminals', description: 'Terminal inventory provisioned under a store.', action: 'Provision terminal', fields: [F('terminalCode'),F('terminalName'),{key:'terminalType',label:'Terminal type',options:['SMART_POS','POS','MOBILE_POS','ECOMMERCE']} ] },
      { label: 'Acquirers', endpoint: '/api/acquirers', description: 'Acquiring institutions configured in the simulator.', action: 'Add acquirer', fields: [F('acquirerCode'),F('acquirerName')] },
      { label: 'Networks', endpoint: '/api/payment-networks', description: 'Payment network profiles used by routing.', action: 'Add network', fields: [F('networkCode'),F('networkName')] },
      { label: 'Routing rules', endpoint: '/api/routing-rules', description: 'Priority-based routing by merchant category and currency.', action: 'Create routing rule', fields: [F('ruleCode'),F('mcc','text','MCC'),F('currencyCode','text','Currency code'),F('acquirerId','number'),F('networkId','number'),F('priority','number')] },
      { label: 'Gateway test', endpoint: '/api/gateway/payments/route', method: 'POST', description: 'Route a payment or run the combined route + issuer authorization flow.', mode: 'gateway' },
    ]
  },
  network: {
    eyebrow: 'PAYMENT NETWORK LAB', title: 'Network Simulator', accent: '#7856B8', image: '/images/products/contactless-reader.png',
    subtitle: 'Build, inspect and process ISO 8583 messages through your local payment backend. This is an educational network simulation.',
    tabs: [
      { label: 'ISO 8583 message lab', endpoint: '/api/iso8583/process', method: 'POST', description: 'Submit MTI, bitmap and raw field data to the ISO 8583 parser.', mode: 'iso' },
      { label: 'Gateway authorization', endpoint: '/api/iso8583/gateway/authorize', method: 'POST', description: 'Submit a structured ISO 8583 gateway authorization request.', mode: 'iso' },
      { label: 'Data element explorer', endpoint: '', description: 'Browse the local parser field registry and the current implementation coverage.', mode: 'de-reference' },
    ]
  },
  issuer: {
    eyebrow: 'ISSUER PROCESSING · CARDHOLDER SERVICES', title: 'Issuer Simulator', accent: '#398A83', image: '/images/products/payment-cards.png',
    subtitle: 'Explore cardholders, issued cards, accounts and issuer authorization decisions using your local backend.',
    tabs: [
      { label: 'Customers', endpoint: '/api/customers', description: 'Cardholders registered with the issuer.', action: 'Add customer', fields: [F('firstName'),F('lastName'),F('email','email'),F('phoneNumber')] },
      { label: 'Cards', endpoint: '/api/cards', description: 'Issued payment cards and lifecycle status. Use a token, never a real card number.', action: 'Issue card', fields: [F('customerId','number'),F('cardToken'),F('maskedCardNumber'),{key:'cardType',options:['CREDIT','DEBIT']},{key:'cardStatus',options:['ACTIVE','BLOCKED','EXPIRED']},F('expiryMonth','number'),F('expiryYear','number')] },
      { label: 'Accounts', endpoint: '/api/accounts', description: 'Issuer accounts, currency and balances.', action: 'Create account', fields: [F('customerId','number'),F('accountNumber'),{key:'accountType',options:['SAVINGS','CURRENT']},{key:'accountStatus',options:['ACTIVE','BLOCKED','CLOSED']},F('currencyCode'),F('balance','number')] },
      { label: 'Authorization', endpoint: '/api/authorizations', method: 'POST', description: 'Submit an issuer authorization using the backend AuthorizationRequest contract.', mode: 'auth' },
      { label: 'Account holds', endpoint: '/api/accounts/{accountId}/authorization-holds', description: 'Inspect authorization holds for an issuer account.' },
    ]
  },
  admin: {
    eyebrow: 'CONTROL CENTRE · FINANCIAL OPERATIONS', title: 'Admin & Operations', accent: '#6E67B5', image: '/images/products/receipt-printer.png',
    subtitle: 'Monitor risk, manual investigations, disputes, clearing, settlement and reconciliation.',
    tabs: [
      { label: 'Risk assessments', endpoint: '/api/risk/assessments', description: 'Paged risk decisions produced by the authorization engine.' },
      { label: 'Review queue', endpoint: '/api/operations/reviews/queue', description: 'Transactions requiring operational investigation.' },
      { label: 'Review cases', endpoint: '/api/operations/reviews', description: 'Manual review case register.' },
      { label: 'Review actions', endpoint: '', method: 'POST', description: 'Create a review case from a risk assessment, assign it, add notes or resolve it.', mode: 'review-actions' },
      { label: 'Disputes', endpoint: '/api/disputes', description: 'Dispute lifecycle and case records.', action: 'Create dispute', fields: [F('authorizationTransactionId','number'),F('disputedAmount','number'),F('reasonCode'),F('cardholderExplanation'),F('currencyCode')] },
      { label: 'Dispute actions', endpoint: '', method: 'POST', description: 'Inspect a dispute, attach evidence, start review and record a resolution.', mode: 'dispute-actions' },
      { label: 'Clearing', endpoint: '/api/clearing/batches', description: 'Create and inspect clearing batches.', action: 'Create clearing batch', fields: [F('batchReference'),F('currencyCode'),F('clearingDate','date')] },
      { label: 'Settlements', endpoint: '/api/settlements/batches', description: 'Merchant settlement batches.', action: 'Create settlement batch', fields: [F('clearingBatchId','number'),F('merchantCode'),F('settlementReference')] },
      { label: 'Complete settlement', endpoint: '', method: 'POST', description: 'Complete an existing settlement batch after reviewing its records.', mode: 'settlement-complete' },
      { label: 'Reconciliation', endpoint: '/api/reconciliation/runs', description: 'Run a reconciliation for a settlement batch.', action: 'Run reconciliation', fields: [F('settlementBatchId','number')], mode: 'reconcile' },
      { label: 'Users', endpoint: '/api/admin/users', description: 'Application users and assigned roles.', action: 'Create user', fields: [F('username'),F('email','email'),F('password','password'),{key:'role',options:['ADMIN','OPERATIONS','MERCHANT']}] },
      { label: 'Merchant mappings', endpoint: '/api/admin/merchant-users', description: 'Assign enabled MERCHANT application users to merchant businesses without editing MySQL.', mode: 'merchant-mappings' },
    ]
  }
};

const defaultForms: Record<string, Record<string,string>> = {
  '/api/gateway/payments/route': { transactionReference:`GW-${Date.now()}`, merchantCode:'MER-1001', terminalCode:'POS-PUNE-001', cardToken:'CARD-TOKEN-001', amount:'125.50', currencyCode:'INR', mcc:'5411' },
  '/api/authorizations': { transactionReference:`AUTH-${Date.now()}`, cardToken:'CARD-TOKEN-001', transactionAmount:'125.50', currencyCode:'INR', merchantId:'MER-1001', merchantCategoryCode:'5411', transactionType:'PURCHASE' },
  reviewActions: { riskAssessmentId:'1', reviewCaseId:'1', username:'ops.admin', text:'Reviewed supporting transaction details.', decision:'APPROVED' },
  disputeActions: { disputeId:'1', actor:'ops.admin', notes:'Evidence reviewed.', evidenceType:'RECEIPT', description:'Merchant receipt attached for investigation.', documentReference:'LOCAL-DOC-001', outcome:'WON_BY_MERCHANT', resolution:'Dispute reviewed in local simulator.' },
  settlementComplete: { settlementBatchId:'1' },
};
const knownElements: Record<number,{name:string;format:string;max:string}> = {
  2:{name:'Primary Account Number (PAN)',format:'LLVAR',max:'Up to 19'},
  3:{name:'Processing Code',format:'FIXED',max:'6'},
  4:{name:'Transaction Amount',format:'FIXED',max:'12'},
  7:{name:'Transmission Date and Time',format:'FIXED',max:'10'},
  11:{name:'System Trace Audit Number (STAN)',format:'FIXED',max:'6'},
  18:{name:'Merchant Category Code (MCC)',format:'FIXED',max:'4'},
  38:{name:'Authorization Identification Response',format:'FIXED',max:'6'},
  39:{name:'Response Code',format:'FIXED',max:'2'},
  48:{name:'Additional Data',format:'LLLVAR',max:'Up to 999'},
  49:{name:'Currency Code, Transaction',format:'FIXED',max:'3'},
};
const dataElementRows = Array.from({length:128},(_,index)=>{
  const number=index+1; const item=knownElements[number];
  return {number,name:number===1?'Secondary bitmap indicator':item?.name||'Not configured in local backend registry',format:item?.format||'—',max:item?.max||'—',implemented:Boolean(item)};
});
const titleCase = (s: string) => s.replace(/([A-Z])/g,' $1').replace(/^./,c=>c.toUpperCase());
function rowsFrom(value: unknown): Record<string, any>[] {
  if (Array.isArray(value)) return value.filter(v => v && typeof v === 'object');
  if (value && typeof value === 'object') {
    const obj = value as Record<string, any>;
    for (const key of ['content','items','data','records','results']) if (Array.isArray(obj[key])) return obj[key];
    return [obj];
  }
  return [];
}
function responseMessage(value: any) { return value?.message || value?.detail || value?.processingMessage || value?.routingStatus || 'Backend response received'; }
function Metric({label,value,icon,tint}:{label:string;value:string;icon:ReactNode;tint:string}) { return <Paper elevation={0} sx={{p:2,border:'1px solid #eee7e1',borderRadius:3,height:'100%'}}><Stack direction="row" justifyContent="space-between" alignItems="center"><Typography fontSize={10} color="text.secondary" fontWeight={850} letterSpacing={1}>{label}</Typography><Avatar variant="rounded" sx={{width:36,height:36,bgcolor:tint,color:'#26364d'}}>{icon}</Avatar></Stack><Typography fontSize={22} fontWeight={900} color="#17243A" mt={1}>{value}</Typography></Paper>; }
function JsonResponse({value}:{value:any}) { return <Paper elevation={0} sx={{p:2.2,border:'1px solid #e7eaf0',borderRadius:3,minHeight:210,bgcolor:'#fbfcfe'}}><Stack direction="row" alignItems="center" gap={1}><BadgeCheck size={17} color="#16845B"/><Typography fontWeight={850}>Backend response</Typography></Stack>{value ? <><Alert severity="success" sx={{my:1}}>{responseMessage(value)}</Alert><Box component="pre" sx={{whiteSpace:'pre-wrap',wordBreak:'break-word',fontSize:11.5,lineHeight:1.65,color:'#263B59',bgcolor:'#f2f5f9',p:1.5,borderRadius:2,maxHeight:330,overflow:'auto'}}>{JSON.stringify(value,null,2)}</Box></> : <Stack alignItems="center" justifyContent="center" minHeight={140} color="text.secondary"><Workflow size={28}/><Typography fontSize={12} mt={1}>Your live processor response will appear here.</Typography></Stack>}</Paper>; }

export default function OperationsWorkspace({kind}:{kind:Kind}) {
  const cfg = configs[kind] || configs.acquirer;
  const role = sessionStorage.getItem('discover_role') || '';
  const availableTabs = kind === 'admin' && role === 'OPERATIONS'
    ? cfg.tabs.filter(item => item.label !== 'Users' && item.label !== 'Merchant mappings')
    : cfg.tabs;
  const [tab,setTab] = useState(0);
  const current = availableTabs[Math.min(tab,availableTabs.length-1)] || availableTabs[0];
  const [data,setData] = useState<Record<string,any>[]>([]);
  const [loading,setLoading] = useState(false);
  const [error,setError] = useState('');
  const [result,setResult] = useState<any>(null);
  const [search,setSearch] = useState('');
  const [showForm,setShowForm] = useState(false);
  const [form,setForm] = useState<Record<string,string>>({});
  const [mti,setMti] = useState('0200');
  const [bitmap,setBitmap] = useState('F23C448128E08000');
  const [rawData,setRawData] = useState('4111111111111111');
  const [isoMode,setIsoMode] = useState<'parser'|'gateway'>('parser');
  const [deSearch,setDeSearch] = useState('');
  const [merchantId,setMerchantId] = useState('1');
  const [accountId,setAccountId] = useState('1');
  const [storeId,setStoreId] = useState('1');
  const [mappingUsers,setMappingUsers] = useState<any[]>([]);
  const [mappingMerchants,setMappingMerchants] = useState<any[]>([]);
  const [mappingUsername,setMappingUsername] = useState('');
  const [mappingMerchantCode,setMappingMerchantCode] = useState('');
  const [mappingBusy,setMappingBusy] = useState(false);
  const special = Boolean(current.mode && current.mode !== 'reconcile');
  const postOnly = current.method === 'POST';
  const safeEndpoint = current.endpoint.replace('{merchantId}',merchantId || '1').replace('{storeId}',storeId || '1').replace('{accountId}',accountId || '1');

  const load = useCallback(async () => {
    if (postOnly || current.mode === 'auth' || current.mode === 'iso' || current.mode === 'gateway') { setData([]); setError(''); return; }
    setLoading(true); setError('');
    try {
      const url = current.mode === 'reconcile' ? '/api/reconciliation/runs' : safeEndpoint;
      const response = await api.get(url);
      setData(rowsFrom(response.data)); setResult(null);
    } catch (e) { setData([]); setError(errorMessage(e)); }
    finally { setLoading(false); }
  }, [postOnly,current.mode,safeEndpoint]);

  useEffect(() => {
    setResult(null); setData([]); setError(''); setShowForm(false); setSearch('');
    setForm({...defaultForms[current.endpoint] || (current.mode==='review-actions'?defaultForms.reviewActions:current.mode==='dispute-actions'?defaultForms.disputeActions:current.mode==='settlement-complete'?defaultForms.settlementComplete:{})});
    if (current.mode === 'iso') {
      const gatewayMode = current.endpoint.includes('/gateway/');
      setIsoMode(gatewayMode ? 'gateway' : 'parser');
      setMti(gatewayMode ? '0100' : '0200');
      setBitmap(gatewayMode ? '3220400000018000' : '3220400002008000');
      const privateValue = 'TOKEN=CARD-TOKEN-001|MERCHANT=MER-1001|TERMINAL=POS-PUNE-001';
      setRawData(gatewayMode ? `00000000000001255012081530451234565411${String(privateValue.length).padStart(3,'0')}${privateValue}356` : '0000000000000125501208153045123456541100356');
    }
    if (!postOnly && current.mode !== 'auth' && current.mode !== 'iso' && current.mode !== 'gateway' && current.mode !== 'de-reference' && current.mode !== 'review-actions' && current.mode !== 'dispute-actions' && current.mode !== 'settlement-complete' && current.label !== 'Stores' && current.label !== 'POS terminals') void load();
  }, [current.endpoint, current.label, current.mode, postOnly, load]);

  useEffect(() => {
    if (current.mode !== 'merchant-mappings') return;
    let cancelled = false;
    setMappingBusy(true);
    Promise.all([api.get('/api/admin/users'), api.get('/api/merchants')])
      .then(([usersResponse, merchantsResponse]) => {
        if (cancelled) return;
        const users = Array.isArray(usersResponse.data) ? usersResponse.data : [];
        const merchants = Array.isArray(merchantsResponse.data) ? merchantsResponse.data : [];
        setMappingUsers(users.filter((u:any) => u.role === 'MERCHANT' && u.enabled));
        setMappingMerchants(merchants.filter((m:any) => m.status === 'ACTIVE'));
        setMappingUsername((old:string) => old || users.find((u:any) => u.role === 'MERCHANT' && u.enabled)?.username || '');
        setMappingMerchantCode((old:string) => old || merchants.find((m:any) => m.status === 'ACTIVE')?.merchantCode || '');
      })
      .catch(e => { if (!cancelled) setError(errorMessage(e)); })
      .finally(() => { if (!cancelled) setMappingBusy(false); });
    return () => { cancelled = true; };
  }, [current.mode]);

  const saveMerchantMapping = async () => {
    if (!mappingUsername || !mappingMerchantCode) { setError('Choose both a MERCHANT user and a merchant business.'); return; }
    setMappingBusy(true); setError(''); setResult(null);
    try {
      const response = await api.post('/api/admin/merchant-users', { username: mappingUsername, merchantCode: mappingMerchantCode });
      setResult(response.data);
      const refreshed = await api.get('/api/admin/merchant-users');
      setData(rowsFrom(refreshed.data));
    } catch (e) { setError(errorMessage(e)); }
    finally { setMappingBusy(false); }
  };

  const makePayload = () => {
    if (current.mode === 'iso') return { mti, bitmap: bitmap.trim().toUpperCase(), rawData };
    const numeric = new Set(['amount','transactionAmount','customerId','expiryMonth','expiryYear','acquirerId','networkId','priority','balance','disputedAmount','authorizationTransactionId','clearingBatchId']);
    const values: Record<string,any> = {...form};
    Object.keys(values).forEach(key => { if (numeric.has(key)) values[key] = values[key] === '' ? null : Number(values[key]); });
    if (current.mode === 'auth') return values;
    if (current.mode === 'gateway') return values;
    return values;
  };

  const execute = async (action?: 'route'|'authorize') => {
    setLoading(true); setError(''); setResult(null);
    try {
      let response;
      if (current.mode === 'iso') response = await api.post(current.endpoint, makePayload());
      else if (current.mode === 'gateway') response = await api.post(action === 'authorize' ? '/api/gateway/payments/authorize' : '/api/gateway/payments/route', makePayload());
      else if (current.mode === 'auth') response = await api.post('/api/authorizations', makePayload());
      else if (current.mode === 'reconcile') response = await api.post(`${current.endpoint}?settlementBatchId=${encodeURIComponent(form.settlementBatchId || '')}`);
      else response = await api.post(current.endpoint, makePayload());
      setResult(response.data);
      if (!special) { setShowForm(false); await load(); }
    } catch (e) { setError(errorMessage(e)); }
    finally { setLoading(false); }
  };

  const runOperationalAction = async (action: string) => {
    const id = form.reviewCaseId || form.disputeId || form.settlementBatchId;
    if (action === 'review-create' && !form.riskAssessmentId) { setError('Enter a risk assessment ID first.'); return; }
    if (action !== 'review-create' && !id) { setError('Enter the required record ID first.'); return; }
    setLoading(true); setError(''); setResult(null);
    try {
      let response;
      if (action === 'review-assign') response = await api.post(`/api/operations/reviews/${id}/assign`, { username: form.username });
      else if (action === 'review-note') response = await api.post(`/api/operations/reviews/${id}/notes`, { text: form.text });
      else if (action === 'review-resolve') response = await api.post(`/api/operations/reviews/${id}/resolve?decision=${encodeURIComponent(form.decision || 'APPROVED')}`, { text: form.text });
      else if (action === 'dispute-get') response = await api.get(`/api/disputes/${id}`);
      else if (action === 'dispute-evidence') response = await api.post(`/api/disputes/${id}/evidence`, { submittedBy: form.actor, evidenceType: form.evidenceType, description: form.description, documentReference: form.documentReference });
      else if (action === 'dispute-submit') response = await api.post(`/api/disputes/${id}/submit-evidence`, { actor: form.actor, notes: form.notes });
      else if (action === 'dispute-review') response = await api.post(`/api/disputes/${id}/start-review`, { actor: form.actor, notes: form.notes });
      else if (action === 'dispute-resolve') response = await api.post(`/api/disputes/${id}/resolve`, { outcome: form.outcome, actor: form.actor, resolution: form.resolution });
      else response = await api.post(`/api/settlements/batches/${id}/complete`);
      setResult(response.data); 
    } catch (e) { setError(errorMessage(e)); }
    finally { setLoading(false); }
  };

  const filtered = useMemo(() => data.filter(row => { if (!search) return true; try { return JSON.stringify(row).toLowerCase().includes(search.toLowerCase()); } catch { return Object.values(row).join(' ').toLowerCase().includes(search.toLowerCase()); } }), [data,search]);
  const columns = useMemo(() => {
    const keys = new Set<string>(); filtered.slice(0,20).forEach(row => Object.keys(row || {}).forEach(key => { if (row[key] === null || typeof row[key] !== 'object') keys.add(key); }));
    return [...keys].slice(0,8);
  }, [filtered]);
  const bitmapBits = useMemo(() => bitmap.trim().toUpperCase().split('').flatMap(ch => { const n=parseInt(ch,16); return Number.isNaN(n)?[]:[8,4,2,1].map(bit=>Boolean(n&bit)); }),[bitmap]);
  const validBitmap = /^[0-9A-Fa-f]{16}([0-9A-Fa-f]{16})?$/.test(bitmap.trim());

  const loadScoped = async () => {
    const endpoint = current.label === 'Stores' ? `/api/merchants/${merchantId}/stores` : `/api/stores/${storeId}/terminals`;
    setLoading(true); setError('');
    try { const response = await api.get(endpoint); setData(rowsFrom(response.data)); }
    catch(e) { setData([]); setError(errorMessage(e)); }
    finally { setLoading(false); }
  };
  const createScoped = async () => {
    const endpoint = current.label === 'Stores' ? `/api/merchants/${merchantId}/stores` : `/api/stores/${storeId}/terminals`;
    setLoading(true); setError('');
    try { const response = await api.post(endpoint, makePayload()); setResult(response.data); setShowForm(false); await loadScoped(); }
    catch(e) { setError(errorMessage(e)); }
    finally { setLoading(false); }
  };

  return <Stack spacing={2.5} className="workspace-page">
    <Box className="workspace-hero ecommerce-workspace-hero" sx={{'--workspace-accent':cfg.accent} as any}>
      <Box className="workspace-hero-copy"><Typography className="eyebrow">{cfg.eyebrow}</Typography><Typography variant="h4" fontWeight={900}>{cfg.title}</Typography><Typography className="hero-subtitle">{cfg.subtitle}</Typography><Stack direction="row" gap={1} mt={2} flexWrap="wrap"><Chip icon={<ShieldCheck size={14}/>} label="Local Spring Boot integration" size="small"/><Chip icon={<Activity size={14}/>} label="Educational payment lab" size="small"/></Stack></Box>
      <Box className="workspace-hero-product"><img src={cfg.image} alt="Payment technology hardware and commerce workspace"/><Box className="hero-product-shade"/></Box>
    </Box>
    <Box className="workspace-metrics-grid">
      <Metric label="ACTIVE WORKSPACE" value={cfg.title} icon={<Waypoints size={18}/>} tint="#eaf0fb"/>
      <Metric label="VISIBLE RECORDS" value={String(data.length)} icon={<FileText size={18}/>} tint="#fff0e8"/>
      <Metric label="CONNECTION STATUS" value={error?'Needs attention':'Ready to connect'} icon={error?<CircleAlert size={18}/>:<CheckCircle2 size={18}/>} tint="#e7f6ef"/>
    </Box>
    <Paper elevation={0} className="workspace-panel">
      <Box className="workspace-tabs"><Tabs value={tab} onChange={(_,v)=>setTab(v)} variant="scrollable" scrollButtons="auto" allowScrollButtonsMobile>{availableTabs.map(t=><Tab key={t.label} label={t.label}/>)}</Tabs></Box>
      <Box p={{xs:1.5,md:2.5}}>
        <Stack direction={{xs:'column',md:'row'}} alignItems={{md:'center'}} justifyContent="space-between" gap={1.5} mb={2}>
          <Box><Typography fontWeight={900} fontSize={19}>{current.label}</Typography><Typography color="text.secondary" fontSize={12}>{current.description}</Typography></Box>
          <Stack direction="row" gap={1} flexWrap="wrap" alignItems="center">
            {!special && current.label !== 'Stores' && current.label !== 'POS terminals' && <TextField size="small" placeholder="Search records" value={search} onChange={e=>setSearch(e.target.value)} slotProps={{input:{startAdornment:<Search size={15} style={{marginRight:7,color:'#8B98AA'}}/>}}}/>}
            {!postOnly && current.label !== 'Stores' && current.label !== 'POS terminals' && <Button variant="outlined" startIcon={<RefreshCw size={15}/>} onClick={()=>void load()} disabled={loading}>Refresh</Button>}
          </Stack>
        </Stack>
        {error && <Alert severity="error" sx={{mb:2}} onClose={()=>setError('')}>{error}</Alert>}

        {current.mode === 'merchant-mappings' && <Grid container spacing={2}>
          <Grid size={{xs:12,lg:5}}>
            <Paper variant="outlined" sx={{p:2.2,borderRadius:3}}>
              <Typography fontWeight={900} mb={.5}>Assign merchant user</Typography>
              <Typography color="text.secondary" fontSize={12} mb={2}>Choose an enabled user with MERCHANT role and the merchant business this login should represent. Saving an existing username updates its active association.</Typography>
              <Stack spacing={1.5}>
                <TextField select fullWidth size="small" label="Merchant application user" value={mappingUsername} onChange={e=>setMappingUsername(e.target.value)} disabled={mappingBusy}>
                  {mappingUsers.map((u:any)=><MenuItem key={u.userId} value={u.username}>{u.username} · {u.email}</MenuItem>)}
                </TextField>
                <TextField select fullWidth size="small" label="Merchant business" value={mappingMerchantCode} onChange={e=>setMappingMerchantCode(e.target.value)} disabled={mappingBusy}>
                  {mappingMerchants.map((m:any)=><MenuItem key={m.merchantId} value={m.merchantCode}>{m.displayName} · {m.merchantCode}</MenuItem>)}
                </TextField>
                <Button fullWidth variant="contained" disabled={mappingBusy || !mappingUsername || !mappingMerchantCode} onClick={()=>void saveMerchantMapping()}>{mappingBusy?'Saving…':'Save merchant mapping'}</Button>
                <Alert severity="info">A user must have the MERCHANT role. This action updates the mapping through the backend API; no manual SQL is needed.</Alert>
              </Stack>
            </Paper>
          </Grid>
          <Grid size={{xs:12,lg:7}}>
            <Paper variant="outlined" sx={{p:2.2,borderRadius:3}}>
              <Stack direction="row" justifyContent="space-between" alignItems="center" mb={1.5}>
                <Box><Typography fontWeight={900}>Existing merchant mappings</Typography><Typography color="text.secondary" fontSize={12}>Backend records for users currently associated with merchants.</Typography></Box>
                <Button size="small" startIcon={<RefreshCw size={14}/>} onClick={()=>void load()} disabled={loading || mappingBusy}>Refresh</Button>
              </Stack>
              {data.length===0 ? <Alert severity="info">No mapping records returned. Save a mapping or refresh.</Alert> : <Box sx={{overflowX:'auto'}}><Table size="small"><TableHead><TableRow>{['Username','Merchant','Merchant code','Status'].map(x=><TableCell key={x}>{x}</TableCell>)}</TableRow></TableHead><TableBody>{data.map((row:any)=><TableRow key={row.mappingId}><TableCell>{row.username}</TableCell><TableCell>{row.merchantName}</TableCell><TableCell>{row.merchantCode}</TableCell><TableCell><Chip size="small" label={row.status} color={row.status==='ACTIVE'?'success':'default'}/></TableCell></TableRow>)}</TableBody></Table></Box>}
            </Paper>
            {result && <Box mt={2}><JsonResponse value={result}/></Box>}
          </Grid>
        </Grid>}

        {current.mode === 'review-actions' && <Grid container spacing={2}><Grid size={{xs:12,lg:7}}><Paper variant="outlined" sx={{p:2.2,borderRadius:3}}><Typography fontWeight={900}>Manual review actions</Typography><Typography color="text.secondary" fontSize={12} mb={2}>Operate on a review case ID returned by the Review cases tab.</Typography><Grid container spacing={1.5}><Grid size={{xs:12,sm:6}}><TextField fullWidth size="small" label="Risk assessment ID (create case)" value={form.riskAssessmentId||''} onChange={e=>setForm(v=>({...v,riskAssessmentId:e.target.value}))}/></Grid><Grid size={{xs:12,sm:6}}><TextField fullWidth size="small" label="Review case ID" value={form.reviewCaseId||''} onChange={e=>setForm(v=>({...v,reviewCaseId:e.target.value}))}/></Grid><Grid size={{xs:12,sm:6}}><TextField fullWidth size="small" label="Assignee username" value={form.username||''} onChange={e=>setForm(v=>({...v,username:e.target.value}))}/></Grid><Grid size={{xs:12}}><TextField fullWidth multiline minRows={2} size="small" label="Investigator note / resolution text" value={form.text||''} onChange={e=>setForm(v=>({...v,text:e.target.value}))}/></Grid><Grid size={{xs:12,sm:6}}><TextField select fullWidth size="small" label="Decision" value={form.decision||'APPROVED'} onChange={e=>setForm(v=>({...v,decision:e.target.value}))}><MenuItem value="APPROVED">APPROVED</MenuItem><MenuItem value="DECLINED">DECLINED</MenuItem></TextField></Grid></Grid><Stack direction="row" flexWrap="wrap" gap={1} mt={2}><Button variant="outlined" onClick={()=>void runOperationalAction('review-create')}>Create from risk ID</Button><Button variant="outlined" onClick={()=>void runOperationalAction('review-assign')} disabled={loading}>Assign case</Button><Button variant="outlined" onClick={()=>void runOperationalAction('review-note')} disabled={loading}>Add note</Button><Button variant="contained" onClick={()=>void runOperationalAction('review-resolve')} disabled={loading}>Resolve case</Button></Stack></Paper></Grid><Grid size={{xs:12,lg:5}}><JsonResponse value={result}/></Grid></Grid>}

        {current.mode === 'dispute-actions' && <Grid container spacing={2}><Grid size={{xs:12,lg:7}}><Paper variant="outlined" sx={{p:2.2,borderRadius:3}}><Typography fontWeight={900}>Dispute case actions</Typography><Typography color="text.secondary" fontSize={12} mb={2}>Use a dispute ID from the Disputes register. These actions call the matching dispute lifecycle endpoints.</Typography><Grid container spacing={1.5}>{[['disputeId','Dispute ID'],['actor','Actor'],['evidenceType','Evidence type'],['documentReference','Document reference'],['outcome','Resolution outcome']].map(([key,label])=><Grid key={key} size={{xs:12,sm:6}}>{key==='outcome'?<TextField select fullWidth size="small" label={label} value={form[key]||'WON_BY_MERCHANT'} onChange={e=>setForm(v=>({...v,[key]:e.target.value}))}><MenuItem value="WON_BY_MERCHANT">WON_BY_MERCHANT</MenuItem><MenuItem value="LOST_BY_MERCHANT">LOST_BY_MERCHANT</MenuItem><MenuItem value="REJECTED">REJECTED</MenuItem></TextField>:<TextField fullWidth size="small" label={label} value={form[key]||''} onChange={e=>setForm(v=>({...v,[key]:e.target.value}))}/>}</Grid>)}<Grid size={{xs:12}}><TextField fullWidth size="small" multiline minRows={2} label="Evidence description / notes" value={form.description||form.notes||''} onChange={e=>setForm(v=>({...v,description:e.target.value,notes:e.target.value}))}/></Grid><Grid size={{xs:12}}><TextField fullWidth size="small" multiline minRows={2} label="Resolution" value={form.resolution||''} onChange={e=>setForm(v=>({...v,resolution:e.target.value}))}/></Grid></Grid><Stack direction="row" flexWrap="wrap" gap={1} mt={2}><Button variant="outlined" onClick={()=>void runOperationalAction('dispute-get')}>Load case</Button><Button variant="outlined" onClick={()=>void runOperationalAction('dispute-evidence')}>Add evidence</Button><Button variant="outlined" onClick={()=>void runOperationalAction('dispute-submit')}>Submit evidence</Button><Button variant="outlined" onClick={()=>void runOperationalAction('dispute-review')}>Start review</Button><Button variant="contained" onClick={()=>void runOperationalAction('dispute-resolve')}>Resolve dispute</Button></Stack></Paper></Grid><Grid size={{xs:12,lg:5}}><JsonResponse value={result}/></Grid></Grid>}

        {current.mode === 'settlement-complete' && <Grid container spacing={2}><Grid size={{xs:12,md:5}}><Paper variant="outlined" sx={{p:2.2,borderRadius:3}}><Typography fontWeight={900}>Complete settlement batch</Typography><Typography color="text.secondary" fontSize={12} mb={2}>Enter an existing settlement batch ID after reviewing its records.</Typography><TextField fullWidth size="small" label="Settlement batch ID" type="number" value={form.settlementBatchId||''} onChange={e=>setForm(v=>({...v,settlementBatchId:e.target.value}))}/><Button variant="contained" sx={{mt:2}} disabled={loading||!form.settlementBatchId} onClick={()=>void runOperationalAction('settlement-complete')}>Complete settlement</Button></Paper></Grid><Grid size={{xs:12,md:7}}><JsonResponse value={result}/></Grid></Grid>}

        {current.mode === 'de-reference' && <Paper variant="outlined" sx={{p:2,borderRadius:3}}>
          <Stack direction={{xs:'column',sm:'row'}} justifyContent="space-between" alignItems={{sm:'center'}} gap={1} mb={2}>
            <Box><Typography fontWeight={900}>ISO 8583 Data Element reference</Typography><Typography color="text.secondary" fontSize={12}>128 bitmap positions. Highlighted fields are defined in this project's current Java FieldDefinitionRegistry.</Typography></Box>
            <TextField size="small" placeholder="Search DE number or name" value={deSearch} onChange={e=>setDeSearch(e.target.value)} />
          </Stack>
          <Alert severity="info" sx={{mb:2}}>The local backend currently defines DE2, DE3, DE4, DE7, DE11, DE18, DE38, DE39, DE48 and DE49. Other entries are shown as not configured; they are not claimed to be parseable by this backend.</Alert>
          <Box sx={{display:'grid',gridTemplateColumns:{xs:'1fr',sm:'1fr 1fr',lg:'1fr 1fr 1fr'},gap:1}}>
            {dataElementRows.filter(row=>`${row.number} ${row.name}`.toLowerCase().includes(deSearch.toLowerCase())).map(row=><Paper key={row.number} variant="outlined" sx={{p:1.25,borderRadius:2,borderColor:row.implemented?'#bfe2cd':'#eceff3',bgcolor:row.implemented?'#f4fbf6':'#fff'}}><Stack direction="row" justifyContent="space-between" alignItems="center" gap={1}><Typography fontWeight={900} fontSize={12}>DE{String(row.number).padStart(2,'0')}</Typography><Chip size="small" label={row.implemented?'In local registry':'Reference only'} color={row.implemented?'success':'default'}/></Stack><Typography fontSize={12} fontWeight={750} mt={.6}>{row.name}</Typography><Typography fontSize={10} color="text.secondary" mt={.3}>Format: {row.format} · Max: {row.max}</Typography></Paper>)}
          </Box>
        </Paper>}

        {current.mode === 'iso' && <Grid container spacing={2}>
          <Grid size={{xs: 12, lg: 7}}><Paper variant="outlined" sx={{p:2.2,borderRadius:3}}>
            <Stack direction="row" justifyContent="space-between" alignItems="center" gap={1}><Typography fontWeight={900}>ISO 8583 message builder</Typography><Chip size="small" color="info" label={isoMode==='parser'?'Parser mode':'Gateway integration mode'}/></Stack>
            <Typography fontSize={12} color="text.secondary" mb={2}>MTI and bitmap are protocol metadata. Raw data must match your backend's configured field definitions.</Typography>
            <Grid container spacing={1.5}>
              <Grid size={{xs: 12, sm: 3}}><TextField select fullWidth label="MTI" size="small" value={mti} onChange={e=>setMti(e.target.value)}>{['0100','0110','0200','0210','0400','0410','0800','0810'].map(v=><MenuItem key={v} value={v}>{v}</MenuItem>)}</TextField></Grid>
              <Grid size={{xs: 12, sm: 9}}><TextField fullWidth label="Bitmap (hexadecimal)" size="small" value={bitmap} error={!validBitmap} onChange={e=>setBitmap(e.target.value.toUpperCase())} helperText={validBitmap?'16 hex chars = primary bitmap; 32 = primary + secondary':'Enter 16 or 32 hexadecimal characters'}/></Grid>
              <Grid size={{xs: 12}}><TextField fullWidth multiline minRows={3} label="Raw data (fields in bitmap order)" value={rawData} onChange={e=>setRawData(e.target.value)} helperText="Use simulator test data only. The parser validates the field stream against backend definitions."/></Grid>
            </Grid>
            <Box className="iso-preview"><Typography fontSize={10} fontWeight={900} letterSpacing={1}>MESSAGE PREVIEW</Typography><Stack direction="row" gap={1} mt={1} flexWrap="wrap"><Chip size="small" label={`MTI ${mti}`}/><Chip size="small" label={`${bitmapBits.length} bits`}/><Chip size="small" label={`${rawData.length} raw characters`}/></Stack></Box>
            <Typography fontSize={11} fontWeight={900} mt={2} mb={1}>BITMAP VISUALIZER · FIRST 64 POSITIONS</Typography>
            <Box className="bitmap-grid">{bitmapBits.slice(0,64).map((active,i)=><Tooltip key={i} title={`DE ${i+1} · ${active?'Present':'Absent'}`}><Box className={`bitmap-cell ${active?'active':''}`}><b>{i+1}</b><span>{active?'ON':'OFF'}</span></Box></Tooltip>)}</Box>
            <Button variant="contained" onClick={()=>void execute()} disabled={loading||!validBitmap||!mti||!rawData.trim()} startIcon={loading?<CircularProgress size={14} color="inherit"/>:<ArrowUpRight size={15}/>} sx={{mt:2}}> {isoMode==='gateway'?'Authorize ISO8583 message':'Process ISO8583 message'}</Button>
          </Paper></Grid>
          <Grid size={{xs: 12, lg: 5}}><JsonResponse value={result}/><Paper variant="outlined" sx={{p:2,borderRadius:3,mt:2}}><Typography fontWeight={900} mb={1}>MTI quick reference</Typography>{[['0100','Authorization request'],['0110','Authorization response'],['0200','Financial transaction request'],['0210','Financial transaction response'],['0400','Reversal request'],['0800','Network management']].map(([code,label])=><Stack key={code} direction="row" justifyContent="space-between" py={.55}><Typography fontFamily="monospace" fontWeight={850}>{code}</Typography><Typography color="text.secondary" fontSize={12}>{label}</Typography></Stack>)}</Paper></Grid>
        </Grid>}

        {current.mode === 'gateway' && <Grid container spacing={2}>
          <Grid size={{xs: 12, lg: 7}}><Paper variant="outlined" sx={{p:2.2,borderRadius:3}}><Typography fontWeight={900}>Gateway route evaluation</Typography><Typography color="text.secondary" fontSize={12} mb={2}>Use an active merchant, registered terminal and a currency/MCC combination with an active routing rule.</Typography>
            <Grid container spacing={1.5}>{Object.entries(form).filter(([key])=>key!=='__show').map(([key,value])=><Grid size={{xs: 12, sm: 6}} key={key}><TextField fullWidth size="small" label={titleCase(key)} value={value} onChange={e=>setForm(v=>({...v,[key]:e.target.value}))} type={key==='amount'?'number':'text'}/></Grid>)}</Grid>
            <Stack direction={{xs:'column',sm:'row'}} gap={1.2} mt={2}><Button variant="outlined" onClick={()=>void execute('route')} disabled={loading} startIcon={<Router size={15}/>}>Route only</Button><Button variant="contained" onClick={()=>void execute('authorize')} disabled={loading} startIcon={loading?<CircularProgress size={14} color="inherit"/>:<ShieldCheck size={15}/>}>Route + issuer authorize</Button></Stack>
          </Paper></Grid><Grid size={{xs: 12, lg: 5}}><JsonResponse value={result}/><Alert severity="info" sx={{mt:2}}>Routing success means the acquirer/network route was selected. It does not by itself mean the issuer approved the payment.</Alert></Grid>
        </Grid>}

        {current.mode === 'auth' && <Grid container spacing={2}><Grid size={{xs: 12, lg: 7}}><Paper variant="outlined" sx={{p:2.2,borderRadius:3}}><Typography fontWeight={900}>Issuer authorization request</Typography><Typography color="text.secondary" fontSize={12} mb={2}>This form follows the backend AuthorizationRequest fields. Use a simulator card token, not a raw PAN.</Typography><Grid container spacing={1.5}>{Object.entries(form).map(([key,value])=><Grid size={{xs: 12, sm: 6}} key={key}><TextField fullWidth size="small" label={titleCase(key)} value={value} onChange={e=>setForm(v=>({...v,[key]:e.target.value}))} type={key==='transactionAmount'?'number':'text'}/></Grid>)}</Grid><Button variant="contained" onClick={()=>void execute()} disabled={loading} sx={{mt:2}} startIcon={loading?<CircularProgress size={14} color="inherit"/>:<CreditCard size={15}/>}>Submit issuer authorization</Button></Paper></Grid><Grid size={{xs: 12, lg: 5}}><JsonResponse value={result}/></Grid></Grid>}

        {current.mode === 'reconcile' && <Grid container spacing={2}><Grid size={{xs: 12, md: 5}}><Paper variant="outlined" sx={{p:2.2,borderRadius:3}}><Typography fontWeight={900}>Run reconciliation</Typography><Typography color="text.secondary" fontSize={12} mb={2}>Provide an existing settlement batch ID to reconcile its records.</Typography><TextField fullWidth size="small" label="Settlement batch ID" type="number" value={form.settlementBatchId||''} onChange={e=>setForm(v=>({...v,settlementBatchId:e.target.value}))}/><Button variant="contained" sx={{mt:2}} disabled={loading||!form.settlementBatchId} onClick={()=>void execute()}>Run reconciliation</Button></Paper></Grid><Grid size={{xs: 12, md: 7}}><JsonResponse value={result}/></Grid></Grid>}

        {(current.label === 'Stores' || current.label === 'POS terminals') && <Paper variant="outlined" sx={{p:2,borderRadius:3,mb:2}}><Grid container spacing={1.5} alignItems="center"><Grid size={{xs: 12, sm: 4}}><TextField fullWidth size="small" type="number" label={current.label==='Stores'?'Merchant database ID':'Store database ID'} value={current.label==='Stores'?merchantId:storeId} onChange={e=>current.label==='Stores'?setMerchantId(e.target.value):setStoreId(e.target.value)}/></Grid><Grid size={{xs: 12, sm: 'auto'}}><Button variant="outlined" onClick={()=>void loadScoped()} disabled={loading}>Load records</Button></Grid><Grid size={{xs: 12, sm: 'auto'}}><Button variant="contained" startIcon={<Plus size={15}/>} onClick={()=>setShowForm(v=>!v)}>{current.action}</Button></Grid></Grid></Paper>}

        {!special && current.mode !== 'reconcile' && <>
          {current.label === 'Account holds' && <Stack direction={{xs:'column',sm:'row'}} gap={1} mb={2}><TextField size="small" type="number" label="Account ID" value={accountId} onChange={e=>setAccountId(e.target.value)}/><Button variant="outlined" onClick={()=>void load()}>Load account holds</Button></Stack>}
          {current.label !== 'Stores' && current.label !== 'POS terminals' && current.action && <Box display="flex" justifyContent="flex-end" mb={1}><Button variant="contained" startIcon={<Plus size={15}/>} onClick={()=>setShowForm(v=>!v)}>{showForm?'Close form':current.action}</Button></Box>}
          {showForm && <Paper variant="outlined" sx={{p:2.2,borderRadius:3,mb:2}}><Typography fontWeight={900} mb={1.5}>{current.action}</Typography><Grid container spacing={1.5}>{(current.fields||[]).map(field=><Grid size={{xs: 12, sm: 6, md: 4}} key={field.key}>{field.options?<TextField select fullWidth size="small" label={field.label||titleCase(field.key)} value={form[field.key]||''} onChange={e=>setForm(v=>({...v,[field.key]:e.target.value}))}>{field.options.map(option=><MenuItem value={option} key={option}>{option}</MenuItem>)}</TextField>:<TextField fullWidth size="small" required={field.required} type={field.type||'text'} label={field.label||titleCase(field.key)} helperText={field.helper} value={form[field.key]||''} onChange={e=>setForm(v=>({...v,[field.key]:e.target.value}))}/>}</Grid>)}</Grid><Stack direction="row" gap={1} mt={2}><Button variant="contained" disabled={loading} onClick={()=>current.label==='Stores'||current.label==='POS terminals'?void createScoped():void execute()}>{current.label==='Disputes'?'Create dispute':'Save record'}</Button><Button onClick={()=>{setForm({});setShowForm(false);}}>Cancel</Button></Stack></Paper>}
          <Paper variant="outlined" sx={{borderRadius:3,overflow:'hidden'}}>
            <Stack direction="row" alignItems="center" justifyContent="space-between" p={2}><Box><Typography fontWeight={900}>Operational records</Typography><Typography color="text.secondary" fontSize={12}>Live records returned by the backend API.</Typography></Box><Chip label={`${filtered.length} records`} size="small"/></Stack><Divider/>
            {loading?<Stack alignItems="center" py={7}><CircularProgress size={25}/><Typography color="text.secondary" fontSize={12} mt={1}>Loading backend records…</Typography></Stack>:filtered.length===0?<Stack alignItems="center" py={7} color="text.secondary"><FileText size={30}/><Typography fontWeight={850} mt={1}>No records to display</Typography><Typography fontSize={12}>Use refresh or create a record if this endpoint supports it.</Typography></Stack>:<Box sx={{overflowX:'auto'}}><Table size="small"><TableHead><TableRow>{columns.map(column=><TableCell key={column} sx={{fontSize:10,fontWeight:900,color:'#718096',letterSpacing:.6,whiteSpace:'nowrap'}}>{titleCase(column).toUpperCase()}</TableCell>)}</TableRow></TableHead><TableBody>{filtered.map((row,index)=><TableRow hover key={row.id??row.customerId??row.batchId??row.merchantId??index}>{columns.map(column=><TableCell key={column} sx={{fontSize:12,whiteSpace:'nowrap',maxWidth:280}}>{row[column]===null||row[column]===undefined?'—':typeof row[column]==='object'?JSON.stringify(row[column]):String(row[column])}</TableCell>)}</TableRow>)}</TableBody></Table></Box>}
          </Paper>
        </>}
      </Box>
    </Paper>
  </Stack>;
}
