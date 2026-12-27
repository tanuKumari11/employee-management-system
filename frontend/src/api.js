const API_URL = (process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080').replace(/\/+$/, '');

async function send(path, { method = 'GET', json, token } = {}) {
  const headers = {};
  if (json) headers['Content-Type'] = 'application/json';
  if (token) headers.Authorization = `Bearer ${token}`;
  try {
    return await fetch(API_URL + path, { method, headers, body: json && JSON.stringify(json) });
  } catch {
    throw new Error('Could not reach the server. Please try again in a minute.');
  }
}

async function check(response) {
  if (response.ok) return response;
  const body = await response.json().catch(() => null);
  const error = new Error(body?.detail || (response.status === 403
    ? 'Your role is not allowed to do this.' : `The server returned an error (${response.status}).`));
  error.status = response.status;
  throw error;
}

/** Calls the backend. On failure it throws an Error whose message can be shown to the user. */
export async function api(path, options) {
  const response = await check(await send(path, options));
  return response.status === 204 ? null : response.json();
}

/** A normal link cannot send the login token, so the file is fetched first and then saved. */
export async function download(path, token, fileName) {
  const response = await check(await send(path, { token }));
  saveFile(await response.blob(), fileName);
}

export function saveFile(blob, fileName) {
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = fileName;
  link.click();
  URL.revokeObjectURL(url);
}

/** Free servers sleep when nobody uses them. Keeps asking until the server is awake. */
export async function wakeServer() {
  for (let attempt = 0; attempt < 100; attempt++) {
    try {
      await api('/api/health');
      return;
    } catch {
      await new Promise((resolve) => setTimeout(resolve, 4000));
    }
  }
  throw new Error('The server did not start. Please try again later.');
}
