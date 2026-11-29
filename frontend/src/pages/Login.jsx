import { useState } from "react";
import { useAuth } from "../auth/AuthContext.jsx";
import "./login.css";

const DEMOS = [
  { perfil: "Aluno", login: "aluno", senha: "aluno123", cor: "lime" },
  { perfil: "Professor", login: "professor", senha: "professor123", cor: "pink" },
  { perfil: "Secretaria", login: "secretaria", senha: "secretaria123", cor: "yellow" },
];

export default function Login() {
  const { login } = useAuth();
  const [form, setForm] = useState({ login: "", senha: "" });
  const [erro, setErro] = useState(null);
  const [enviando, setEnviando] = useState(false);

  async function entrar(e) {
    e?.preventDefault();
    setEnviando(true);
    setErro(null);
    try {
      await login(form.login, form.senha);
    } catch (err) {
      setErro(err.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <main className="login">
      <section className="login__hero">
        <div className="login__brand"><img src="/matriz.svg" alt="" /> matriz<em>.edu</em></div>
        <h1>
          Monte sua <span className="highlight">grade</span>.<br />
          Sem fila, sem <span className="highlight--pink highlight">papel</span>.
        </h1>
        <p>O sistema de matrículas da universidade: currículo do semestre, vagas em tempo real e cobrança automática.</p>
        <div className="login__grid" aria-hidden>
          {["4", "+", "2", "60", "3", "✦"].map((t, i) => <span key={i} className={`login__tile login__tile--${i}`}>{t}</span>)}
        </div>
        <ul className="login__rules">
          <li><b>4</b> obrigatórias + <b>2</b> optativas</li>
          <li><b>60</b> vagas por disciplina</li>
          <li><b>3</b> alunos para a turma acontecer</li>
        </ul>
      </section>

      <section className="login__panel">
        <form className="card login__card" onSubmit={entrar}>
          <span className="eyebrow">Acesso restrito</span>
          <h2>Entrar</h2>
          <label className="field">
            <span>Usuário</span>
            <input className="input" autoComplete="username" autoFocus required value={form.login}
                   onChange={(e) => setForm({ ...form, login: e.target.value })} />
          </label>
          <label className="field">
            <span>Senha</span>
            <input className="input" type="password" autoComplete="current-password" required value={form.senha}
                   onChange={(e) => setForm({ ...form, senha: e.target.value })} />
          </label>
          {erro && <div className="alert alert--erro" role="alert">{erro}</div>}
          <button className="btn btn--ink btn--block" disabled={enviando}>{enviando ? "Entrando..." : "Entrar →"}</button>
        </form>

        <div className="login__demos">
          <span className="eyebrow">Contas de demonstração</span>
          <div className="row">
            {DEMOS.map((d) => (
              <button key={d.login} type="button" className={`btn btn--sm btn--${d.cor === "yellow" ? "" : d.cor}`}
                      style={d.cor === "yellow" ? { background: "var(--yellow)" } : undefined}
                      onClick={() => setForm({ login: d.login, senha: d.senha })}>
                {d.perfil}
              </button>
            ))}
          </div>
        </div>
      </section>
    </main>
  );
}
