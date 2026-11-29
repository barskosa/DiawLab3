import { useCallback, useEffect, useState } from "react";

/** Carrega dados de uma ou mais rotas da API e expõe `recarregar`. */
export function useApi(carregar, deps = []) {
  const [dados, setDados] = useState(null);
  const [erro, setErro] = useState(null);
  const [carregando, setCarregando] = useState(true);

  // eslint-disable-next-line react-hooks/exhaustive-deps
  const recarregar = useCallback(async () => {
    try {
      setErro(null);
      setDados(await carregar());
    } catch (e) {
      setErro(e);
    } finally {
      setCarregando(false);
    }
  }, deps);

  useEffect(() => { recarregar(); }, [recarregar]);
  return { dados, erro, carregando, recarregar, setDados };
}
