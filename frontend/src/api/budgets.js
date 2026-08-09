import client from './client';

export async function listBudgets(userId) {
  return client.request('/api/budgets', { method: 'GET', query: { userId } });
}

export async function setBudget(dto) {
  return client.request('/api/budgets', { method: 'POST', body: dto });
}

export async function getBudgetForMonth(month, userId) {
  return client.request(`/api/budgets/${encodeURIComponent(month)}`, { method: 'GET', query: { userId } });
}

export async function getBudgetAlert(month, userId) {
  return client.request(`/api/budgets/${encodeURIComponent(month)}/alert`, { method: 'GET', query: { userId } });
}
