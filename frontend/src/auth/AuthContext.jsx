import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { api, sessao } from "../api/client.js";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(() => sessao.ler()?.usuario ?? null);

  const login = useCallback(async (login, senha) => {
    const r = await api.post("/auth/login", { login, senha });
    sessao.salvar(r);
    setUsuario(r.usuario);
    return r.usuario;
  }, []);

  const logout = useCallback(() => {
    sessao.limpar();
    setUsuario(null);
  }, []);

  useEffect(() => {
    const expirou = () => setUsuario(null);
    window.addEventListener("matriz:sessao-expirada", expirou);
    return () => window.removeEventListener("matriz:sessao-expirada", expirou);
  }, []);

  const value = useMemo(() => ({ usuario, login, logout }), [usuario, login, logout]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
