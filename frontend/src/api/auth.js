import client from './client';

export async function login(payload) {
  return client.request('/api/auth/login', { method: 'POST', body: payload });
}

export async function register(payload) {
  return client.request('/api/auth/register', { method: 'POST', body: payload });
}

export async function verifyOtp(payload) {
  return client.request('/api/auth/verify-otp', { method: 'POST', body: payload });
}

export async function resendOtp(email, purpose) {
  return client.request('/api/auth/resend-otp', { method: 'POST', query: { email, purpose } });
}

export async function forgotPassword(email) {
  return client.request('/api/auth/forgot-password', { method: 'POST', query: { email } });
}

export async function resetPassword(otp, payload) {
  return client.request('/api/auth/reset-password', { method: 'POST', query: { otp }, body: payload });
}
