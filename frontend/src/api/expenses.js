import client from './client';

export async function listExpenses(params) {
  // params should include all documented query parameters: userId, keyword, categoryId, startDate, endDate, sortBy, direction, page, size
  return client.request('/api/expenses', { method: 'GET', query: params });
}

export async function createExpense(dto) {
  return client.request('/api/expenses', { method: 'POST', body: dto });
}

export async function getExpense(id, userId) {
  return client.request(`/api/expenses/${id}`, { method: 'GET', query: { userId } });
}

export async function updateExpense(id, dto) {
  return client.request(`/api/expenses/${id}`, { method: 'PUT', body: dto });
}

export async function deleteExpense(id, userId) {
  return client.request(`/api/expenses/${id}`, { method: 'DELETE', query: { userId } });
}
