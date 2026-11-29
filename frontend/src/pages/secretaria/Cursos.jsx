import { useState } from "react";
import { api } from "../../api/client.js";
import { Empty, Field, Loading, Modal, useToast } from "../../components/ui.jsx";
import { useApi } from "../../components/useApi.js";
import { corPara } from "../../utils/format.js";
import { Confirmar, useFormulario } from "./comum.jsx";

function FormCurso({ curso, onSalvo, onClose }) {
  const f = useFormulario({ nome: curso?.nome ?? "", creditos: curso?.creditos ?? 200 });
  const toast = useToast();
  async function salvar(e) {
    e.preventDefault();
    f.limpar();
    try {
      const body = { nome: f.valores.nome, creditos: Number(f.valores.creditos) };
      if (curso) await api.put(`/cursos/${curso.id}`, body); else await api.post("/cursos", body);
      toast(curso ? "Curso atualizado." : "Curso criado.");
      onSalvo();
    } catch (err) { f.falhou(err); }
  }
  return (
    <Modal titulo={curso ? "Editar curso" : "Novo curso"} onClose={onClose}>
      <form onSubmit={salvar} className="stack">
        <div className="form-grid">
          <Field label="Nome" erro={f.erros.nome}><input className="input" required {...f.campo("nome")} /></Field>
          <Field label="Créditos" erro={f.erros.creditos}><input className="input" type="number" min="1" required {...f.campo("creditos")} /></Field>
        </div>
        {f.erroGeral && <div className="alert alert--erro">{f.erroGeral}</div>}
        <div className="form-actions"><button type="button" className="btn" onClick={onClose}>Cancelar</button><button className="btn btn--lime">Salvar</button></div>
      </form>
    </Modal>
  );
}

export default function Cursos() {
  const { dados: catalogo, carregando, recarregar } = useApi(async () => {
    const [cursos, disciplinas] = await Promise.all([api.get("/cursos"), api.get("/disciplinas")]);
    return { cursos, disciplinas };
  });
  const [editando, setEditando] = useState(null);
  const [excluindo, setExcluindo] = useState(null);
  const toast = useToast();
  if (carregando) return <Loading />;
  const dados = catalogo.cursos;
  const disciplinasDo = (cursoId) => catalogo.disciplinas.filter((d) => d.cursoId === cursoId);

  return (
    <main className="page">
      <div className="page-head">
        <div>
          <span className="eyebrow">Secretaria · catálogo</span>
          <h1><span className="highlight">Cursos</span></h1>
          <p>Cada curso tem um nome, um número de créditos e é constituído por diversas disciplinas.</p>
        </div>
        <button className="btn btn--lime" onClick={() => setEditando({})}>+ Novo curso</button>
      </div>
      {dados.length === 0 ? <Empty titulo="Nenhum curso cadastrado" /> : (
        <div className="grid grid--cards">
          {dados.map((c) => (
            <article key={c.id} className="card stack" style={{ alignContent: "start" }}>
              <span className="eyebrow">{c.totalDisciplinas} disciplina(s)</span>
              <h2>{c.nome}</h2>
              <div className="stat"><span className="stat__value">{c.creditos}</span><span className="stat__label">créditos</span></div>
              <div className="chips" aria-label={`Disciplinas de ${c.nome}`}>
                {disciplinasDo(c.id).length === 0 && <small className="muted">Nenhuma disciplina ainda.</small>}
                {disciplinasDo(c.id).map((d) => (
                  <span key={d.id} className="badge badge--plain mono" title={d.nome} style={{ background: corPara(d.codigo) }}>{d.codigo}</span>
                ))}
              </div>
              <div className="row">
                <button className="btn btn--sm" onClick={() => setEditando(c)}>Editar</button>
                <button className="btn btn--sm btn--danger" onClick={() => setExcluindo(c)}>Excluir</button>
              </div>
            </article>
          ))}
        </div>
      )}
      {editando && <FormCurso curso={editando.id ? editando : null} onClose={() => setEditando(null)}
                              onSalvo={() => { setEditando(null); recarregar(); }} />}
      {excluindo && (
        <Confirmar titulo="Excluir curso?" onCancelar={() => setExcluindo(null)} onConfirmar={async () => {
          try { await api.del(`/cursos/${excluindo.id}`); toast("Curso excluído."); recarregar(); }
          catch (e) { toast(e.message, "erro"); }
          setExcluindo(null);
        }}>
          <p>O curso <b>{excluindo.nome}</b> será removido. Cursos com disciplinas ou alunos não podem ser excluídos.</p>
        </Confirmar>
      )}
    </main>
  );
}
