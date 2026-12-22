const BASE = (window.AMAVYE_API_URL || "") + "/api/v1";
class ApiError extends Error { constructor(msg, status) { super(msg); this.status = status; } }

async function chamar(caminho, opcoes) {
  try { return await fetch(BASE + caminho, { credentials: "include", ...opcoes }); }
  catch { throw new ApiError("Sem conexão com o Amavye. Verifique a internet e tente novamente.", 0); }
}

async function api(caminho, { method = "GET", body, dono } = {}) {
  const headers = {};
  if (body) headers["Content-Type"] = "application/json";
  // register e login são isentos de CSRF no backend
  if (method !== "GET" && !/^\/auth\/(login|register)$/.test(caminho)) {
    const r = await chamar("/auth/csrf");
    const t = await r.json().catch(() => null);
    if (t?.token) headers[t.headerName] = t.token;
  }
  if (dono) caminho += (caminho.includes("?") ? "&" : "?") + "ownerId=" + encodeURIComponent(dono);
  const r = await chamar(caminho, { method, headers, body: body && JSON.stringify(body) });
  const json = await r.json().catch(() => null);
  if (r.ok) return json?.data;
  if (r.status === 401 && !caminho.startsWith("/auth/")) dispatchEvent(new Event("sessao-expirada"));
  const padrao = { 401: "Sua sessão terminou. Entre novamente.", 403: "Você não tem permissão para fazer isso." };
  throw new ApiError(json?.message || padrao[r.status] || "Não foi possível concluir. Tente novamente.", r.status);
}
