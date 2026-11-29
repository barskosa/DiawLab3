import { useState } from "react";
import { Modal } from "../../components/ui.jsx";

/** Modal de confirmação para ações destrutivas. */
export function Confirmar({ titulo, children, acao = "Excluir", onConfirmar, onCancelar }) {
  const [enviando, setEnviando] = useState(false);
  return (
    <Modal titulo={titulo} onClose={onCancelar}>
      <div className="stack">{children}</div>
      <div className="form-actions">
        <button className="btn" onClick={onCancelar}>Voltar</button>
        <button className="btn btn--danger" disabled={enviando}
                onClick={async () => { setEnviando(true); try { await onConfirmar(); } finally { setEnviando(false); } }}>
          {acao}
        </button>
      </div>
    </Modal>
  );
}

/** Estado de formulário com erros por campo vindos da API (Bean Validation). */
export function useFormulario(inicial) {
  const [valores, setValores] = useState(inicial);
  const [erros, setErros] = useState({});
  const [erroGeral, setErroGeral] = useState(null);
  const campo = (nome) => ({
    value: valores[nome] ?? "",
    onChange: (e) => setValores((v) => ({ ...v, [nome]: e.target.value })),
    "aria-invalid": erros[nome] ? "true" : undefined,
  });
  const falhou = (e) => { setErros(e.campos ?? {}); setErroGeral(e.message); };
  const limpar = () => { setErros({}); setErroGeral(null); };
  return { valores, setValores, campo, erros, erroGeral, falhou, limpar };
}
