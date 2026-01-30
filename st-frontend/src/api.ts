const BASE_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080/api/data";

function buildUrl(path: string, params?: Record<string, string | number>) {
  const url = new URL(`${BASE_URL}${path}`);
  if (params) Object.entries(params).forEach(([k, v]) => url.searchParams.set(k, String(v)));
  return url.toString();
}

export async function fetchJson<T>(path: string, params?: Record<string, string | number>): Promise<T> {
  const res = await fetch(buildUrl(path, params));
  if (!res.ok) throw new Error(await res.text());
  return (await res.json()) as T;
}