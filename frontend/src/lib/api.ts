export type Credentials = { email: string; password: string };

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api/v1';

export async function apiRequest<T>(path: string, credentials: Credentials, init: RequestInit = {}): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...init,
    headers: {
      Authorization: `Basic ${btoa(Array.from(new TextEncoder().encode(`${credentials.email}:${credentials.password}`), (byte) => String.fromCharCode(byte)).join(''))}`,
      'Content-Type': 'application/json',
      ...init.headers,
    },
  });
  if (!response.ok) {
    if (response.status === 401) throw new Error('Your session has expired. Please sign in again.');
    const body = await response.json().catch(() => null) as { error?: string; message?: string } | null;
    throw new Error(body?.error || body?.message || `Request failed (${response.status})`);
  }
  if (response.status === 204) return undefined as T;
  return response.json() as Promise<T>;
}

export async function registerAccount(data: { firstName: string; lastName: string; email: string; password: string }) {
  const response = await fetch(`${API_BASE_URL}/users`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!response.ok) {
    const body = await response.json().catch(() => null) as { error?: string; fields?: Record<string, string> } | null;
    throw new Error(body?.error || Object.values(body?.fields || {})[0] || `Could not create your account (${response.status}).`);
  }
}
