const BASE = "http://localhost:8080";

export function getSessao() {
  try { return JSON.parse(localStorage.getItem("sessao")); } catch { return null; }
}
export function salvarSessao(s) { localStorage.setItem("sessao", JSON.stringify(s)); }
export function limparSessao() { localStorage.removeItem("sessao"); }

export async function api(caminho, { method = "GET", body } = {}) {
  const sessao = getSessao();
  const headers = { "Content-Type": "application/json" };
  if (sessao?.token) headers.Authorization = `Bearer ${sessao.token}`;

  const resp = await fetch(BASE + caminho, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  });

  if (resp.status === 401 && sessao) {
    limparSessao();
    window.location.href = "/login";
    throw new Error("Sessão expirada. Entre novamente.");
  }
  if (resp.status === 204) return null;

  const dados = await resp.json().catch(() => null);
  if (!resp.ok) {
    const msg = dados?.mensagem || dados?.errors?.[0]?.defaultMessage || dados?.message || `Erro ${resp.status} em ${caminho}`;
    throw new Error(msg);
  }
  return dados;
}