import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

export const api = axios.create({
  baseURL: API_BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

export function setAccessToken(token: string | null) {
  if (token) {
    api.defaults.headers.common.Authorization = `Bearer ${token}`;
    sessionStorage.setItem('discover_access_token', token);
  } else {
    delete api.defaults.headers.common.Authorization;
    sessionStorage.removeItem('discover_access_token');
    sessionStorage.removeItem('discover_username');
    sessionStorage.removeItem('discover_role');
    window.dispatchEvent(new Event('discover-auth-changed'));
  }
}

const savedToken = sessionStorage.getItem('discover_access_token');
if (savedToken) setAccessToken(savedToken);

export type LoginResponse = {
  tokenType: string;
  accessToken: string;
  expiresInSeconds: number;
  userId: number;
  username: string;
  email: string;
  role: string;
};

export type MerchantPosTerminal = {
  terminalId: number;
  terminalCode: string;
  terminalName: string;
  terminalType: string;
  status: string;
  storeId: number;
  storeName: string;
};

export async function getMerchantPosTerminals() {
  const { data } = await api.get<MerchantPosTerminal[]>('/api/merchant-portal/pos-terminals');
  return data;
}

export type PosShift = {
  shiftId: number;
  merchantCode: string;
  terminalCode: string;
  username: string;
  currencyCode: string;
  status: string;
  openingCash: number;
  cashSales: number;
  expectedClosingCash: number;
};

export type PosPayment = {
  posPaymentId: number;
  transactionReference: string;
  merchantCode: string;
  terminalCode: string;
  authorizationTransactionId: number | null;
  holdId: number | null;
  amount: number;
  currencyCode: string;
  status: string;
  message: string;
  createdAt: string;
};

export type CashSale = {
  cashSaleId: number;
  shiftId: number;
  transactionReference: string;
  merchantCode: string;
  terminalCode: string;
  username: string;
  currencyCode: string;
  status: string;
  saleAmount: number;
  amountTendered: number;
  changeDue: number;
  createdAt: string;
};

export async function login(username: string, password: string) {
  const { data } = await api.post<LoginResponse>('/api/auth/login', { username, password });
  setAccessToken(data.accessToken);
  sessionStorage.setItem('discover_username', data.username);
  sessionStorage.setItem('discover_role', data.role);
  window.dispatchEvent(new Event('discover-auth-changed'));
  return data;
}

export async function getActiveShift() {
  const { data } = await api.get<PosShift>('/api/pos/shifts/active');
  return data;
}

export async function getPaymentHistory() {
  const { data } = await api.get<PosPayment[]>('/api/pos/transactions');
  return data;
}

export async function createCardPayment(payload: {
  transactionReference: string; terminalCode: string; cardToken: string; amount: number; currencyCode: string;
}) {
  const { data } = await api.post<PosPayment>('/api/pos/transactions', payload);
  return data;
}

export async function capturePayment(id: number) {
  const { data } = await api.post<PosPayment>(`/api/pos/transactions/${id}/capture`);
  return data;
}

export async function createCashSale(payload: {
  transactionReference: string; terminalCode: string; saleAmount: number; amountTendered: number; currencyCode: string;
}) {
  const { data } = await api.post<CashSale>('/api/pos/cash-sales', payload);
  return data;
}

export async function checkRefundEligibility(id: number) {
  const { data } = await api.get(`/api/pos/transactions/${id}/refunds/eligibility`);
  return data;
}

export async function createRefund(id: number, refundAmount: number, refundReason: string) {
  const refundReference = `WEB-REF-${Date.now()}`;
  const { data } = await api.post(`/api/pos/transactions/${id}/refunds`, {
    refundReference, refundAmount, refundReason,
  });
  return data;
}

export function errorMessage(error: unknown) {
  if (axios.isAxiosError(error)) {
    const body = error.response?.data as { message?: string; detail?: string; error?: string } | undefined;
    return body?.message || body?.detail || body?.error || error.message || 'Backend request failed';
  }
  return error instanceof Error ? error.message : 'Unexpected error';
}
