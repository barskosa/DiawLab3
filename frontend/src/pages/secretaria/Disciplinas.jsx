import { useState } from "react";
import { api } from "../../api/client.js";
import { Empty, Field, Loading, Modal, useToast } from "../../components/ui.jsx";
import { useApi } from "../../components/useApi.js";
import { corPara, formatarMoeda } from "../../utils/format.js";
import { Confirmar, useFormulario } from "./comum.jsx";

function FormDisciplina({ disciplina, cursos, onSalvo, onClose }) {
  const f = useFormulario({
    codigo: disciplina?.codigo ?? "", nome: disciplina?.nome ?? "", creditos: disciplina?.creditos ?? 4,
    valor: disciplina?.valor ?? "", cursoId: disciplina?.cursoId ?? cursos[0]?.id ?? "",
  });
  const toast = useToast();
  async function salvar(e) {
    e.preventDefault();
    f.limpar();
    const body = { ...f.valores, creditos: Number(f.valores.creditos), valor: Number(f.valores.valor) };
    try {
      if (disciplina) await api.put(`/disciplinas/${disciplina.id}`, body); else await api.post("/disciplinas", body);
      toast(disciplina ? "Disciplina atualizada." : "Disciplina criada.");
      onSalvo();
    } catch (err) { f.falhou(err); }
  }
  return (
    <Modal titulo={disciplina ? "Editar disciplina" : "Nova disciplina"} onClose={onClose}>
      <form onSubmit={salvar} className="stack">
        <div className="form-grid">
          <Field label="Código" erro={f.erros.codigo}><input className="input mono" required placeholder="ES108" {...f.campo("codigo")} /></Field>
          <Field label="Créditos" erro={f.erros.creditos}><input className="input" type="number" min="1" max="20" required {...f.campo("creditos")} /></Field>
        </div>
        <Field label="Nome" erro={f.erros.nome}><input className="input" required {...f.campo("nome")} /></Field>
        <div className="form-grid">
          <Field label="Valor (R$)" erro={f.erros.valor}><input className="input" type="number" min="0" step="0.01" required {...f.campo("valor")} /></Field>
          <Field label="Curso" erro={f.erros.cursoId}>
            <select className="select" required {...f.campo("cursoId")}>
              {cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
            </select>
          </Field>
        </div>
        {f.erroGeral && <div className="alert alert--erro">{f.erroGeral}</div>}
        <div className="form-actions"><button type="button" className="btn" onClick={onClose}>Cancelar</button><button className="btn btn--lime">Salvar</button></div>
      </form>
    </Modal>
  );
}

export default function Disciplinas() {
  const [curso, setCurso] = useState("");
  const { dados, carregando, recarregar } = useApi(async () => {
    const [disciplinas, cursos] = await Promise.all([api.get("/disciplinas"), api.get("/cursos")]);
    return { disciplinas, cursos };
  });
  const [editando, setEditando] = useState(null);
  const [excluindo, setExcluindo] = useState(null);
  const toast = useToast();
  if (carregando) return <Loading />;
  const lista = dados.disciplinas.filter((d) => !curso || d.cursoId === curso);

  return (
    <main className="page">
      <div className="page-head">
        <div>
          <span className="eyebrow">Secretaria · catálogo</span>
          <h1><span className="highlight--pink highlight">Disciplinas</span></h1>
          <p>Disciplinas que compõem cada curso. O valor é enviado ao sistema de cobranças.</p>
        </div>
        <button className="btn btn--lime" disabled={!dados.cursos.length} onClick={() => setEditando({})}>+ Nova disciplina</button>
      </div>
      <div className="chips">
        <button className="chip" aria-pressed={!curso} onClick={() => setCurso("")}>Todos os cursos</button>
        {dados.cursos.map((c) => <button key={c.id} className="chip" aria-pressed={curso === c.id} onClick={() => setCurso(c.id)}>{c.nome}</button>)}
      </div>
      {lista.length === 0 ? <Empty titulo="Nenhuma disciplina" /> : (
        <div className="table-wrap">
          <table>
            <thead><tr><th>Código</th><th>Disciplina</th><th>Curso</th><th className="num">Créditos</th><th className="num">Valor</th><th /></tr></thead>
            <tbody>
              {lista.map((d) => (
                <tr key={d.id}>
                  <td><span className="badge badge--plain mono" style={{ background: corPara(d.codigo) }}>{d.codigo}</span></td>
                  <td><b>{d.nome}</b></td>
                  <td>{d.cursoNome}</td>
                  <td className="num">{d.creditos}</td>
                  <td className="num">{formatarMoeda(d.valor)}</td>
                  <td><div className="row-actions">
                    <button className="btn btn--sm" onClick={() => setEditando(d)}>Editar</button>
                    <button className="btn btn--sm btn--danger" onClick={() => setExcluindo(d)}>Excluir</button>
                  </div></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {editando && <FormDisciplina disciplina={editando.id ? editando : null} cursos={dados.cursos}
                                   onClose={() => setEditando(null)} onSalvo={() => { setEditando(null); recarregar(); }} />}
      {excluindo && (
        <Confirmar titulo="Excluir disciplina?" onCancelar={() => setExcluindo(null)} onConfirmar={async () => {
          try { await api.del(`/disciplinas/${excluindo.id}`); toast("Disciplina excluída."); recarregar(); }
          catch (e) { toast(e.message, "erro"); }
          setExcluindo(null);
        }}>
          <p><b>{excluindo.codigo} — {excluindo.nome}</b> será removida. Disciplinas já ofertadas não podem ser excluídas.</p>
        </Confirmar>
      )}
    </main>
  );
}
