import { api } from './posApi';

export type MerchantRow = Record<string, unknown>;

export type MerchantDashboard = {
  [key: string]: unknown;
};

export async function getMerchantPortalResource<T = unknown>(path: string, params?: Record<string, unknown>) {
  const { data } = await api.get<T>(`/api/merchant-portal/${path}`, { params });
  return data;
}

export async function downloadMerchantStatement() {
  const response = await api.get('/api/merchant-portal/statements/transactions.csv', {
    responseType: 'blob',
  });
  const blobUrl = URL.createObjectURL(response.data);
  const anchor = document.createElement('a');
  anchor.href = blobUrl;
  anchor.download = 'merchant-transactions.csv';
  document.body.appendChild(anchor);
  anchor.click();
  anchor.remove();
  URL.revokeObjectURL(blobUrl);
}
