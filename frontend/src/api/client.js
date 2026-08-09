const envBase = import.meta.env.VITE_API_BASE_URL
const BASE = envBase && envBase.trim()
  ? envBase
  : typeof window !== 'undefined' && window.location?.origin
  ? window.location.origin
  : 'http://localhost:8080'

function buildUrl(path, query) {
  const url = path.startsWith('http://') || path.startsWith('https://')
    ? new URL(path)
    : new URL(path, BASE)

  if (query && typeof query === 'object') {
    Object.entries(query).forEach(([k, v]) => {
      if (v === undefined || v === null) return
      url.searchParams.append(k, Array.isArray(v) ? v.join(',') : String(v))
    })
  }
  return url.toString()
}

async function request(path, { method = 'GET', query, body, responseType = 'json' } = {}) {
  const url = buildUrl(path, query);
  const init = { method, headers: {} };
  if (body !== undefined && body !== null) {
    init.headers['Content-Type'] = 'application/json';
    init.body = JSON.stringify(body);
  }

  const res = await fetch(url, init);
  if (!res.ok) {
    const text = await res.text();
    const err = new Error(text || `HTTP ${res.status}`);
    err.status = res.status;
    throw err;
  }

  if (responseType === 'blob') return await res.blob();
  if (responseType === 'arraybuffer') return await res.arrayBuffer();
  if (responseType === 'text') return await res.text();
  return await res.json();
}

export default {
  BASE,
  buildUrl,
  request,
};
