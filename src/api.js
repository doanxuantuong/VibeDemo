const API_URL = import.meta.env.VITE_API_URL?.replace(/\/$/, '') || '';
export const apiEnabled = Boolean(API_URL);
export async function api(path, options = {}) {
  if (!API_URL) throw new Error('Chưa cấu hình VITE_API_URL trong file .env');
  const token = localStorage.getItem('bn-token');
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  });
  const data = response.status === 204 ? null : await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data?.message || `Yêu cầu thất bại (${response.status})`);
  return data;
}
