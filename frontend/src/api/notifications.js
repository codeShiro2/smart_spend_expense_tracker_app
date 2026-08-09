import client from './client'

export async function listNotifications(userId) {
  if (!userId) throw new Error('userId is required')
  return await client.request('/api/notifications', { query: { userId } })
}

export async function listUnread(userId) {
  if (!userId) throw new Error('userId is required')
  return await client.request('/api/notifications/unread', { query: { userId } })
}

export async function markRead(id, userId) {
  if (!id) throw new Error('id is required')
  if (!userId) throw new Error('userId is required')
  return await client.request(`/api/notifications/${id}/read`, { method: 'PATCH', query: { userId }, responseType: 'text' })
}

export async function markAllRead(userId) {
  if (!userId) throw new Error('userId is required')
  return await client.request('/api/notifications/read-all', { method: 'PATCH', query: { userId }, responseType: 'text' })
}

export default { listNotifications, listUnread, markRead, markAllRead }

