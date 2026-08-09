import client from './client';

export async function getPdf(userId, month) {
  const blob = await client.request('/api/reports/pdf', { method: 'GET', query: { userId, month }, responseType: 'blob' });
  return blob;
}

export async function getExcel(userId, month) {
  const blob = await client.request('/api/reports/excel', { method: 'GET', query: { userId, month }, responseType: 'blob' });
  return blob;
}

export function downloadBlob(blob, filename) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename || 'download';
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}
