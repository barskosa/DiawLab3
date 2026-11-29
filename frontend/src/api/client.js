const BASE = (import.meta.env?.VITE_API_URL || "/api").replace(/\/$/, "");
const CHAVE = "matriz.sessao";

export class ApiError extends Error {
  constructor(status, mensagem, campos = {}) {
    super(mensagem);
    this.status = status;
    this.campos = campos;
  }
}

export const sessao = {
  ler() {
    try {
      const s = JSON.parse(localStorage.getItem(CHAVE));
      return s && new Date(s.expiraEm) > new Date() ? s : null;
    } catch {
      return null;
    }
  },
  salvar(s) { localStorage.setItem(CHAVE, JSON.stringify(s)); },
  limpar() { localStorage.removeItem(CHAVE); },
};

async function request(method, path, body) {
  const headers = { Accept: "application/json" };
  const atual = sessao.ler();
  if (atual) headers.Authorization = `Bearer ${atual.token}`;
  if (body !== undefined) headers["Content-Type"] = "application/json";

  let res;
  try {
    res = await fetch(BASE + path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
  } catch {
    throw new ApiError(0, "Não foi possível conectar à API. Verifique se o back-end está em execução.");
  }
  if (res.status === 204) return null;
  const data = await res.json().catch(() => null);
  if (!res.ok) {
    if (res.status === 401 && path !== "/auth/login") {
      sessao.limpar();
      window.dispatchEvent(new Event("matriz:sessao-expirada"));
    }
    throw new ApiError(res.status, data?.mensagem || `Erro ${res.status}`, data?.campos || {});
  }
  return data;
}

export const api = {
  get: (p) => request("GET", p),
  post: (p, b = {}) => request("POST", p, b),
  put: (p, b) => request("PUT", p, b),
  del: (p) => request("DELETE", p),
};
