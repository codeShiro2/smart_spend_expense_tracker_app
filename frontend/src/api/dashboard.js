import client from './client';

export async function getStats(userId, month) {
  return client.request('/api/dashboard', { method: 'GET', query: { userId, month } });
}
