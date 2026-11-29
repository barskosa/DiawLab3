import { useEffect, useMemo, useState } from "react";
import { api } from "../../api/client.js";
import { Badge, Empty, Field, Loading, Meter, Modal, useToast } from "../../components/ui.jsx";
import { useApi } from "../../components/useApi.js";
import { corPara, formatarData, formatarMoeda, proximoSemestre } from "../../utils/format.js";
import { Confirmar, useFormulario } from "./comum.jsx";
import "./secretaria.css";

const PASSOS = [["EM_PREPARACAO", "Preparação"], ["MATRICULAS_ABERTAS", "Matrículas abertas"], ["MATRICULAS_ENCERRADAS", "Encerrado"]];

function Timeline({ status }) {
  const atual = PASSOS.findIndex((p) => p[0] === status);
  return (
    <div className="timeline">
      {PASSOS.map(([k, r], i) => (
        <span key={k} className="row" style={{ gap: 10 }}>
          <span className={`timeline__passo${i < atual || (i === atual && i === 2) ? " timeline__passo--feito" : i === atual ? " timeline__passo--atual" : ""}`}>{r}</span>
          {i < PASSOS.length - 1 && <span className="timeline__seta">→</span>}
        </span>
      ))}
    </div>
  );
}

function FormSemestre({ onSalvo, onClose }) {
  const hoje = new Date().toISOString().slice(0, 10);
  const f = useFormulario({ semestre: proximoSemestre(), inicio: hoje, fim: hoje });
  async function salvar(e) {
    e.preventDefault();
    f.limpar();
    try { onSalvo(await api.post("/curriculos", f.valores)); } catch (err) { f.falhou(err); }
  }
  return (
    <Modal titulo="Gerar currículo do semestre" onClose={onClose}>
      <form onSubmit={salvar} className="stack">
        <Field label="Semestre" erro={f.erros.semestre}><input className="input mono" placeholder="2027/1" required {...f.campo("semestre")} /></Field>
        <div className="form-grid">
          <Field label="Início das matrículas" erro={f.erros.inicio}><input className="input" type="date" required {...f.campo("inicio")} /></Field>
          <Field label="Fim das matrículas" erro={f.erros.fim}><input className="input" type="date" required {...f.campo("fim")} /></Field>
        </div>
        {f.erroGeral && <div className="alert alert--erro">{f.erroGeral}</div>}
        <div className="form-actions"><button type="button" className="btn" onClick={onClose}>Cancelar</button><button className="btn btn--lime">Gerar currículo</button></div>
      </form>
    </Modal>
  );
}

function Periodo({ curriculo, onSalvo }) {
  const f = useFormulario({ inicio: curriculo.inicio, fim: curriculo.fim });
  const toast = useToast();
  useEffect(() => { f.setValores({ inicio: curriculo.inicio, fim: curriculo.fim }); }, [curriculo.id, curriculo.inicio, curriculo.fim]); // eslint-disable-line
  async function salvar(e) {
    e.preventDefault();
    f.limpar();
    try { await api.put(`/curriculos/${curriculo.id}/periodo`, f.valores); toast("Período atualizado."); onSalvo(); }
    catch (err) { f.falhou(err); toast(err.message, "erro"); }
  }
  const editavel = curriculo.status !== "MATRICULAS_ENCERRADAS";
  return (
    <form onSubmit={salvar} className="row" style={{ alignItems: "flex-end" }}>
      <Field label="Início"><input className="input" type="date" disabled={!editavel} {...f.campo("inicio")} /></Field>
      <Field label="Fim"><input className="input" type="date" disabled={!editavel} {...f.campo("fim")} /></Field>
      {editavel && <button className="btn btn--sm">Salvar período</button>}
    </form>
  );
}

function Detalhe({ curriculo, disciplinas, professores, onMudou }) {
  const toast = useToast();
  const { dados: ofertas, carregando, recarregar } = useApi(() => api.get(`/curriculos/${curriculo.id}/ofertas`), [curriculo.id]);
  const [nova, setNova] = useState({ disciplinaId: "", professorId: "" });
  const [confirmando, setConfirmando] = useState(null);
  const [resultado, setResultado] = useState(null);
  const [removendo, setRemovendo] = useState(null);

  const disponiveis = useMemo(() => disciplinas.filter((d) => !ofertas?.some((o) => o.disciplina.id === d.id)), [disciplinas, ofertas]);
  const editavel = curriculo.status !== "MATRICULAS_ENCERRADAS";
  const atualizar = async () => { await recarregar(); onMudou(); };

  async function ofertar(e) {
    e.preventDefault();
    try {
      await api.post(`/curriculos/${curriculo.id}/ofertas`, nova);
      toast("Disciplina ofertada no semestre.");
      setNova({ disciplinaId: "", professorId: nova.professorId });
      atualizar();
    } catch (err) { toast(err.message, "erro"); }
  }

  async function trocarProfessor(oferta, professorId) {
    try { await api.put(`/curriculos/${curriculo.id}/ofertas/${oferta.id}/professor`, { professorId }); toast("Professor atualizado."); recarregar(); }
    catch (err) { toast(err.message, "erro"); }
  }

  async function executar(acao) {
    try {
      if (acao === "abrir") {
        await api.post(`/curriculos/${curriculo.id}/abrir`);
        toast(`Matrículas de ${curriculo.semestre} abertas!`);
      } else {
        setResultado(await api.post(`/curriculos/${curriculo.id}/encerrar`));
      }
      atualizar();
    } catch (err) { toast(err.message, "erro"); }
    setConfirmando(null);
  }

  const vaoAtivar = ofertas?.filter((o) => o.inscritos >= o.minimo).length ?? 0;
  const vaoCancelar = (ofertas?.length ?? 0) - vaoAtivar;

  return (
    <section className="stack" style={{ gap: 24 }}>
      <div className="card stack">
        <div className="spread">
          <div>
            <span className="eyebrow">Currículo do semestre</span>
            <h2 className="mono" style={{ fontSize: "2.2rem" }}>{curriculo.semestre}</h2>
          </div>
          <div className="row">
            {curriculo.status === "EM_PREPARACAO" && <button className="btn btn--lime" onClick={() => setConfirmando("abrir")}>▶ Abrir matrículas</button>}
            {curriculo.status === "MATRICULAS_ABERTAS" && <button className="btn btn--pink" onClick={() => setConfirmando("encerrar")}>■ Encerrar período</button>}
          </div>
        </div>
        <Timeline status={curriculo.status} />
        <Periodo curriculo={curriculo} onSalvo={onMudou} />
        {curriculo.status === "MATRICULAS_ABERTAS" && !curriculo.aceitaMatriculas && (
          <div className="alert">Hoje está fora das datas do período: alunos não conseguem se matricular.</div>
        )}
      </div>

      {editavel && (
        <form className="card card--flat row" onSubmit={ofertar} style={{ alignItems: "flex-end" }}>
          <Field label="Disciplina">
            <select className="select" required value={nova.disciplinaId} onChange={(e) => setNova({ ...nova, disciplinaId: e.target.value })}>
              <option value="">Selecione...</option>
              {disponiveis.map((d) => <option key={d.id} value={d.id}>{d.codigo} — {d.nome}</option>)}
            </select>
          </Field>
          <Field label="Professor responsável">
            <select className="select" required value={nova.professorId} onChange={(e) => setNova({ ...nova, professorId: e.target.value })}>
              <option value="">Selecione...</option>
              {professores.map((p) => <option key={p.id} value={p.id}>{p.nome}</option>)}
            </select>
          </Field>
          <button className="btn btn--ink">+ Ofertar</button>
        </form>
      )}

      {carregando ? <Loading /> : ofertas.length === 0 ? <Empty titulo="Nenhuma disciplina ofertada">Oferte disciplinas para compor o currículo.</Empty> : (
        <div className="table-wrap">
          <table>
            <thead><tr><th>Disciplina</th><th>Professor</th><th style={{ minWidth: 220 }}>Inscritos</th><th>Status</th><th className="num">Valor</th><th /></tr></thead>
            <tbody>
              {ofertas.map((o) => (
                <tr key={o.id}>
                  <td><span className="badge badge--plain mono" style={{ background: corPara(o.disciplina.codigo) }}>{o.disciplina.codigo}</span> <b>{o.disciplina.nome}</b></td>
                  <td>
                    {editavel ? (
                      <select className="select inline-select" value={o.professor.id} onChange={(e) => trocarProfessor(o, e.target.value)}>
                        {professores.map((p) => <option key={p.id} value={p.id}>{p.nome}</option>)}
                      </select>
                    ) : o.professor.nome}
                  </td>
                  <td><Meter inscritos={o.inscritos} maximo={o.maximo} minimo={o.minimo} /></td>
                  <td><Badge status={o.status} /></td>
                  <td className="num">{formatarMoeda(o.disciplina.valor)}</td>
                  <td><div className="row-actions">
                    {editavel && <button className="btn btn--sm btn--danger" disabled={o.inscritos > 0} title={o.inscritos > 0 ? "Há alunos inscritos" : ""} onClick={() => setRemovendo(o)}>Remover</button>}
                  </div></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {confirmando === "abrir" && (
        <Confirmar titulo={`Abrir matrículas de ${curriculo.semestre}?`} acao="Abrir matrículas" onCancelar={() => setConfirmando(null)} onConfirmar={() => executar("abrir")}>
          <p>Os alunos poderão se matricular e cancelar entre <b>{formatarData(curriculo.inicio)}</b> e <b>{formatarData(curriculo.fim)}</b>.</p>
        </Confirmar>
      )}
      {confirmando === "encerrar" && (
        <Confirmar titulo={`Encerrar o período de ${curriculo.semestre}?`} acao="Encerrar período" onCancelar={() => setConfirmando(null)} onConfirmar={() => executar("encerrar")}>
          <p>Disciplinas com pelo menos 3 alunos ficam <b>ativas</b>; as demais são <b>canceladas</b>. As cobranças são emitidas para todos os alunos.</p>
          <div className="resultado">
            <div className="card card--lime stat card--flat"><span className="stat__value">{vaoAtivar}</span><span className="stat__label">vão ativar</span></div>
            <div className="card stat card--flat" style={{ background: "var(--red)" }}><span className="stat__value">{vaoCancelar}</span><span className="stat__label">vão cancelar</span></div>
          </div>
        </Confirmar>
      )}
      {removendo && (
        <Confirmar titulo="Remover oferta?" acao="Remover" onCancelar={() => setRemovendo(null)} onConfirmar={async () => {
          try { await api.del(`/curriculos/${curriculo.id}/ofertas/${removendo.id}`); toast("Oferta removida."); atualizar(); }
          catch (err) { toast(err.message, "erro"); }
          setRemovendo(null);
        }}>
          <p><b>{removendo.disciplina.codigo}</b> deixará de ser ofertada em {curriculo.semestre}.</p>
        </Confirmar>
      )}
      {resultado && (
        <Modal titulo={`Semestre ${resultado.curriculo.semestre} encerrado`} onClose={() => setResultado(null)}>
          <div className="resultado">
            <div className="card card--lime stat card--flat"><span className="stat__value">{resultado.ofertasAtivas}</span><span className="stat__label">disciplinas ativas</span></div>
            <div className="card stat card--flat" style={{ background: "var(--red)" }}><span className="stat__value">{resultado.ofertasCanceladas}</span><span className="stat__label">canceladas</span></div>
            <div className="card card--yellow stat card--flat"><span className="stat__value">{resultado.matriculasCanceladas}</span><span className="stat__label">matrículas canceladas</span></div>
            <div className="card card--pink stat card--flat"><span className="stat__value">{resultado.alunosNotificados}</span><span className="stat__label">cobranças emitidas</span></div>
          </div>
          <div className="form-actions"><button className="btn btn--ink" onClick={() => setResultado(null)}>Fechar</button></div>
        </Modal>
      )}
    </section>
  );
}

export default function Curriculos() {
  const { dados, carregando, recarregar } = useApi(async () => {
    const [curriculos, disciplinas, professores] = await Promise.all([
      api.get("/curriculos"), api.get("/disciplinas"), api.get("/usuarios?perfil=PROFESSOR"),
    ]);
    return { curriculos, disciplinas, professores };
  });
  const [selecionadoId, setSelecionadoId] = useState(null);
  const [criando, setCriando] = useState(false);
  if (carregando) return <Loading />;

  const selecionado = dados.curriculos.find((c) => c.id === selecionadoId)
    ?? dados.curriculos.find((c) => c.status === "MATRICULAS_ABERTAS") ?? dados.curriculos[0];

  return (
    <main className="page">
      <div className="page-head">
        <div>
          <span className="eyebrow">Secretaria · semestres</span>
          <h1>Currículos <span className="highlight">semestrais</span></h1>
          <p>Gere o currículo de cada semestre, oferte disciplinas com seus professores e controle o período de matrículas.</p>
        </div>
        <button className="btn btn--lime" onClick={() => setCriando(true)}>+ Gerar currículo</button>
      </div>
      {dados.curriculos.length === 0 ? <Empty titulo="Nenhum currículo gerado">Comece gerando o currículo do próximo semestre.</Empty> : (
        <div className="semestres">
          <div className="semestres__lista">
            {dados.curriculos.map((c) => (
              <button key={c.id} className={`card semestre-item${c.id === selecionado?.id ? " semestre-item--ativo" : ""}`} onClick={() => setSelecionadoId(c.id)}>
                <span className="semestre-item__nome">{c.semestre}</span>
                <Badge status={c.status} />
                <small className="mono">{c.totalOfertas} ofertas · {formatarData(c.inicio)} → {formatarData(c.fim)}</small>
              </button>
            ))}
          </div>
          {selecionado && <Detalhe curriculo={selecionado} disciplinas={dados.disciplinas} professores={dados.professores} onMudou={recarregar} />}
        </div>
      )}
      {criando && <FormSemestre onClose={() => setCriando(false)} onSalvo={(c) => { setCriando(false); setSelecionadoId(c.id); recarregar(); }} />}
    </main>
  );
}
