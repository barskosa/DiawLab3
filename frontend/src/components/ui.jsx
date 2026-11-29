import { createContext, useCallback, useContext, useEffect, useState } from "react";
import { nivelOcupacao, rotulo } from "../utils/format.js";

export function Badge({ status, children, plain }) {
  return <span className={`badge badge--${status}${plain ? " badge--plain" : ""}`}>{children ?? rotulo(status)}</span>;
}

export function Meter({ inscritos, maximo, minimo }) {
  const pct = Math.min(100, (inscritos / maximo) * 100);
  const nivel = nivelOcupacao(inscritos, maximo);
  return (
    <div className="meter">
      <div className="meter__bar" role="progressbar" aria-valuenow={inscritos} aria-valuemin={0} aria-valuemax={maximo}
           aria-label={`${inscritos} de ${maximo} vagas ocupadas`}>
        <div className={`meter__fill${nivel !== "ok" ? ` meter__fill--${nivel}` : ""}`} style={{ width: `${pct}%` }} />
        {minimo && <div className="meter__min" style={{ left: `${(minimo / maximo) * 100}%` }} title={`Mínimo: ${minimo}`} />}
      </div>
      <div className="meter__legend">
        <span>{inscritos}/{maximo} alunos</span>
        <span>{inscritos >= (minimo ?? 0) ? "mínimo atingido ✓" : `faltam ${minimo - inscritos} p/ ativar`}</span>
      </div>
    </div>
  );
}

export function Field({ label, erro, children }) {
  return (
    <label className="field">
      <span>{label}</span>
      {children}
      {erro && <small>{erro}</small>}
    </label>
  );
}

export function Modal({ titulo, onClose, children }) {
  useEffect(() => {
    const esc = (e) => e.key === "Escape" && onClose();
    window.addEventListener("keydown", esc);
    return () => window.removeEventListener("keydown", esc);
  }, [onClose]);
  return (
    <div className="modal-backdrop" onMouseDown={(e) => e.target === e.currentTarget && onClose()}>
      <div className="modal" role="dialog" aria-modal="true" aria-label={titulo}>
        <div className="modal__head">
          <h2>{titulo}</h2>
          <button className="btn btn--sm" onClick={onClose} aria-label="Fechar">✕</button>
        </div>
        {children}
      </div>
    </div>
  );
}

export function Empty({ icone = "✦", titulo, children }) {
  return (
    <div className="empty">
      <div className="empty__icon" aria-hidden>{icone}</div>
      <h3>{titulo}</h3>
      {children && <p className="muted">{children}</p>}
    </div>
  );
}

export function Loading() {
  return <div className="loading"><div className="spinner" aria-label="Carregando" /></div>;
}

export function Stat({ valor, rotulo: texto, cor = "card" }) {
  return (
    <div className={`card card--${cor} stat`}>
      <span className="stat__value">{valor}</span>
      <span className="stat__label">{texto}</span>
    </div>
  );
}

/* ---------- Toasts ---------- */
const ToastContext = createContext(() => {});

export function ToastProvider({ children }) {
  const [itens, setItens] = useState([]);
  const notificar = useCallback((mensagem, tipo = "ok") => {
    const id = crypto.randomUUID();
    setItens((t) => [...t, { id, mensagem, tipo }]);
    setTimeout(() => setItens((t) => t.filter((x) => x.id !== id)), 4200);
  }, []);
  return (
    <ToastContext.Provider value={notificar}>
      {children}
      <div className="toasts" aria-live="polite">
        {itens.map((t) => (
          <div key={t.id} className={`toast toast--${t.tipo}`}>
            <span aria-hidden>{t.tipo === "erro" ? "✕" : t.tipo === "info" ? "!" : "✓"}</span>
            {t.mensagem}
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
}

export const useToast = () => useContext(ToastContext);
