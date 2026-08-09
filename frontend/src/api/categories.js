import client from './client';

export async function listCategories(userId) {
  return client.request('/api/categories', { method: 'GET', query: { userId } });
}

export async function createCategory(dto) {
  return client.request('/api/categories', { method: 'POST', body: dto });
}

export async function updateCategory(id, dto) {
  return client.request(`/api/categories/${id}`, { method: 'PUT', body: dto });
}

export async function deleteCategory(id, userId) {
  return client.request(`/api/categories/${id}`, { method: 'DELETE', query: { userId } });
}
