import { useState } from "react";
import { api } from "../../api/client.js";
import { useAuth } from "../../auth/AuthContext.jsx";
import { Badge, Empty, Field, Loading, Modal, useToast } from "../../components/ui.jsx";
import { useApi } from "../../components/useApi.js";
import { iniciais } from "../../utils/format.js";
import { Confirmar, useFormulario } from "./comum.jsx";
import "./secretaria.css";

const ABAS = [["ALUNO", "Alunos"], ["PROFESSOR", "Professores"], ["SECRETARIA", "Secretaria"]];

function FormUsuario({ usuario, perfil, cursos, onSalvo, onClose }) {
  const novo = !usuario;
  const f = useFormulario({
    perfil: usuario?.perfil ?? perfil, nome: usuario?.nome ?? "", login: usuario?.login ?? "", email: usuario?.email ?? "",
    senha: "", matricula: usuario?.matricula ?? "", cursoId: usuario?.cursoId ?? cursos[0]?.id ?? "",
    departamento: usuario?.departamento ?? "", setor: usuario?.setor ?? "",
  });
  const toast = useToast();
  async function salvar(e) {
    e.preventDefault();
    f.limpar();
    const body = { ...f.valores, senha: f.valores.senha || null, email: f.valores.email || null };
    try {
      if (novo) await api.post("/usuarios", body); else await api.put(`/usuarios/${usuario.id}`, body);
      toast(novo ? "Usuário criado." : "Usuário atualizado.");
      onSalvo();
    } catch (err) { f.falhou(err); }
  }
  const p = f.valores.perfil;
  return (
    <Modal titulo={`${novo ? "Novo" : "Editar"} ${ABAS.find((a) => a[0] === p)[1].toLowerCase().replace(/es$|s$/, "")}`} onClose={onClose}>
      <form onSubmit={salvar} className="stack">
        <Field label="Nome completo" erro={f.erros.nome}><input className="input" required {...f.campo("nome")} /></Field>
        <div className="form-grid">
          <Field label="Login" erro={f.erros.login}><input className="input mono" required autoComplete="off" {...f.campo("login")} /></Field>
          <Field label={novo ? "Senha" : "Nova senha (opcional)"} erro={f.erros.senha}>
            <input className="input" type="password" autoComplete="new-password" required={novo} minLength={6} {...f.campo("senha")} />
          </Field>
        </div>
        <Field label="E-mail" erro={f.erros.email}><input className="input" type="email" {...f.campo("email")} /></Field>
        {p === "ALUNO" && (
          <div className="form-grid">
            <Field label="Nº de matrícula" erro={f.erros.matricula}><input className="input mono" required {...f.campo("matricula")} /></Field>
            <Field label="Curso" erro={f.erros.cursoId}>
              <select className="select" required {...f.campo("cursoId")}>{cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}</select>
            </Field>
          </div>
        )}
        {p === "PROFESSOR" && <Field label="Departamento" erro={f.erros.departamento}><input className="input" {...f.campo("departamento")} /></Field>}
        {p === "SECRETARIA" && <Field label="Setor" erro={f.erros.setor}><input className="input" {...f.campo("setor")} /></Field>}
        {f.erroGeral && <div className="alert alert--erro">{f.erroGeral}</div>}
        <div className="form-actions"><button type="button" className="btn" onClick={onClose}>Cancelar</button><button className="btn btn--lime">Salvar</button></div>
      </form>
    </Modal>
  );
}

export default function Usuarios() {
  const { usuario: eu } = useAuth();
  const [perfil, setPerfil] = useState("ALUNO");
  const [busca, setBusca] = useState("");
  const { dados, carregando, recarregar } = useApi(async () => {
    const [usuarios, cursos] = await Promise.all([api.get("/usuarios"), api.get("/cursos")]);
    return { usuarios, cursos };
  });
  const [editando, setEditando] = useState(null);
  const [excluindo, setExcluindo] = useState(null);
  const toast = useToast();
  if (carregando) return <Loading />;

  const cursoNome = Object.fromEntries(dados.cursos.map((c) => [c.id, c.nome]));
  const termo = busca.trim().toLowerCase();
  const lista = dados.usuarios.filter((u) => u.perfil === perfil)
    .filter((u) => !termo || `${u.nome} ${u.login} ${u.matricula ?? ""}`.toLowerCase().includes(termo));

  return (
    <main className="page">
      <div className="page-head">
        <div>
          <span className="eyebrow">Secretaria · pessoas</span>
          <h1>Alunos, professores <span className="highlight">& equipe</span></h1>
          <p>Todos acessam o sistema com usuário e senha. Senhas são armazenadas com hash BCrypt.</p>
        </div>
        <button className="btn btn--lime" onClick={() => setEditando({ perfil })}>+ Novo cadastro</button>
      </div>
      <div className="toolbar spread">
        <div className="tabs" role="tablist">
          {ABAS.map(([k, r]) => (
            <button key={k} role="tab" aria-selected={perfil === k} onClick={() => setPerfil(k)}>
              {r} <span className="mono">({dados.usuarios.filter((u) => u.perfil === k).length})</span>
            </button>
          ))}
        </div>
        <input className="input" style={{ maxWidth: 300 }} placeholder="Buscar por nome, login ou matrícula" value={busca}
               onChange={(e) => setBusca(e.target.value)} aria-label="Buscar" />
      </div>
      {lista.length === 0 ? <Empty titulo="Ninguém por aqui" /> : (
        <div className="table-wrap">
          <table>
            <thead><tr><th>Nome</th><th>Login</th><th>{perfil === "ALUNO" ? "Matrícula / curso" : perfil === "PROFESSOR" ? "Departamento" : "Setor"}</th><th>Perfil</th><th /></tr></thead>
            <tbody>
              {lista.map((u) => (
                <tr key={u.id}>
                  <td><div className="row"><span className="avatar" style={{ width: 34, height: 34, fontSize: "0.8rem" }}>{iniciais(u.nome)}</span>
                    <span><b>{u.nome}</b>{u.email && <><br /><small className="muted">{u.email}</small></>}</span></div></td>
                  <td className="mono">{u.login}</td>
                  <td>{perfil === "ALUNO" ? <><span className="mono">{u.matricula}</span> · {cursoNome[u.cursoId]}</> : (u.departamento ?? u.setor ?? "—")}</td>
                  <td><Badge status={u.perfil} /></td>
                  <td><div className="row-actions">
                    <button className="btn btn--sm" onClick={() => setEditando(u)}>Editar</button>
                    <button className="btn btn--sm btn--danger" disabled={u.id === eu.id} onClick={() => setExcluindo(u)}>Excluir</button>
                  </div></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {editando && <FormUsuario usuario={editando.id ? editando : null} perfil={editando.perfil} cursos={dados.cursos}
                                onClose={() => setEditando(null)} onSalvo={() => { setEditando(null); recarregar(); }} />}
      {excluindo && (
        <Confirmar titulo="Excluir cadastro?" onCancelar={() => setExcluindo(null)} onConfirmar={async () => {
          try { await api.del(`/usuarios/${excluindo.id}`); toast("Cadastro excluído."); recarregar(); }
          catch (e) { toast(e.message, "erro"); }
          setExcluindo(null);
        }}>
          <p><b>{excluindo.nome}</b> perderá o acesso. Alunos com matrículas ativas e professores com disciplinas ofertadas não podem ser excluídos.</p>
        </Confirmar>
      )}
    </main>
  );
}
