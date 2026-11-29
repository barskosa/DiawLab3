import { NavLink, Outlet } from "react-router-dom";
import { useAuth } from "../auth/AuthContext.jsx";
import { iniciais, rotulo } from "../utils/format.js";

const MENUS = {
  ALUNO: [
    { to: "/aluno", rotulo: "Matrícula", end: true },
    { to: "/aluno/historico", rotulo: "Histórico & cobranças" },
  ],
  PROFESSOR: [{ to: "/professor", rotulo: "Minhas turmas", end: true }],
  SECRETARIA: [
    { to: "/secretaria", rotulo: "Visão geral", end: true },
    { to: "/secretaria/curriculos", rotulo: "Currículos" },
    { to: "/secretaria/cursos", rotulo: "Cursos" },
    { to: "/secretaria/disciplinas", rotulo: "Disciplinas" },
    { to: "/secretaria/usuarios", rotulo: "Pessoas" },
    { to: "/secretaria/cobrancas", rotulo: "Cobranças" },
  ],
};

const TICKER = [
  "4 obrigatórias + 2 optativas por semestre",
  "máximo de 60 alunos por disciplina",
  "mínimo de 3 alunos para a disciplina ativar",
  "cancelamentos só dentro do período",
  "cobrança notificada a cada inscrição",
];

export default function Layout() {
  const { usuario, logout } = useAuth();
  const itens = [...TICKER, ...TICKER];
  return (
    <div className="shell">
      <header className="topbar">
        <NavLink to="/" className="brand" aria-label="Matriz — início">
          <img src="/matriz.svg" alt="" />
          <span>matriz<em>.edu</em></span>
        </NavLink>
        <nav className="nav" aria-label="Menu principal">
          {MENUS[usuario.perfil].map((m) => (
            <NavLink key={m.to} to={m.to} end={m.end}>{m.rotulo}</NavLink>
          ))}
        </nav>
        <div className="userbox">
          <div className="userbox__name">
            {usuario.nome}
            <small>{rotulo(usuario.perfil)}{usuario.matricula ? ` · ${usuario.matricula}` : ""}</small>
          </div>
          <div className="avatar" aria-hidden>{iniciais(usuario.nome)}</div>
          <button className="btn btn--sm" onClick={logout}>Sair</button>
        </div>
      </header>
      <div className="ticker" aria-hidden>
        <div className="ticker__track">{itens.map((t, i) => <span key={i}>{t}</span>)}</div>
      </div>
      <Outlet />
    </div>
  );
}
