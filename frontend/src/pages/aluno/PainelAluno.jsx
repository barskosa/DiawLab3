import { useMemo, useState } from "react";
import { api } from "../../api/client.js";
import { useAuth } from "../../auth/AuthContext.jsx";
import { Badge, Empty, Loading, Meter, Modal, useToast } from "../../components/ui.jsx";
import { useApi } from "../../components/useApi.js";
import { corPara, formatarData, formatarMoeda } from "../../utils/format.js";
import "./aluno.css";

function Slots({ matriculas, tipo, maximo, podeCancelar, onCancelar }) {
  const doTipo = matriculas.filter((m) => m.tipo === tipo && m.status === "ATIVA");
  const vazios = Math.max(0, maximo - doTipo.length);
  return (
    <>
      {doTipo.map((m) => (
        <div key={m.id} className={`slot slot--${tipo}`}>
          <span className="slot__tipo">{tipo === "OBRIGATORIA" ? "1ª opção" : "alternativa"}</span>
          <span className="slot__codigo">{m.oferta.disciplina.codigo}</span>
          <span className="slot__nome">{m.oferta.disciplina.nome}</span>
          {m.oferta.status !== "ABERTA" && <Badge status={m.oferta.status} />}
          {podeCancelar && <button className="btn btn--sm" onClick={() => onCancelar(m)}>Cancelar</button>}
        </div>
      ))}
      {Array.from({ length: vazios }, (_, i) => (
        <div key={i} className={`slot slot--vazio slot--${tipo}`}>
          <span className="slot__tipo">{tipo === "OBRIGATORIA" ? "obrigatória" : "optativa"}</span>
          <span>vaga livre na grade</span>
        </div>
      ))}
    </>
  );
}

function CartaoOferta({ oferta, matricula, painel, onMatricular, ocupado }) {
  const aberto = painel.curriculo.aceitaMatriculas;
  const cheioObr = painel.obrigatorias.usadas >= painel.obrigatorias.maximo;
  const cheioOpt = painel.optativas.usadas >= painel.optativas.maximo;
  const bloqueada = !aberto || !oferta.possuiVagas || !!matricula || ocupado;
  return (
    <article className={`card oferta${matricula ? " oferta--inscrito" : ""}`}>
      <div className="oferta__topo" style={{ background: corPara(oferta.disciplina.codigo) }}>
        <span className="oferta__codigo">{oferta.disciplina.codigo}</span>
        {matricula ? <Badge status={matricula.tipo}>Na sua grade</Badge> : <Badge status={oferta.status} />}
      </div>
      <div className="oferta__corpo">
        <h3 className="oferta__nome">{oferta.disciplina.nome}</h3>
        <div className="oferta__meta">
          <span>👤 {oferta.professor.nome}</span>
          <span>◆ {oferta.disciplina.creditos} créditos</span>
          <span>{formatarMoeda(oferta.disciplina.valor)}</span>
          {oferta.disciplina.cursoNome && <span>🎓 {oferta.disciplina.cursoNome}</span>}
        </div>
        <Meter inscritos={oferta.inscritos} maximo={oferta.maximo} minimo={oferta.minimo} />
        {!matricula && (
          <div className="oferta__acoes">
            <button className="btn btn--sm btn--blue" disabled={bloqueada || cheioObr}
                    onClick={() => onMatricular(oferta, "OBRIGATORIA")}>+ Obrigatória</button>
            <button className="btn btn--sm btn--pink" disabled={bloqueada || cheioOpt}
                    onClick={() => onMatricular(oferta, "OPTATIVA")}>+ Optativa</button>
          </div>
        )}
      </div>
    </article>
  );
}

export default function PainelAluno() {
  const { usuario } = useAuth();
  const toast = useToast();
  const { dados: painel, erro, carregando, recarregar } = useApi(() => api.get("/aluno/painel"));
  const [filtro, setFiltro] = useState("todas");
  const [busca, setBusca] = useState("");
  const [ocupado, setOcupado] = useState(false);
  const [cancelando, setCancelando] = useState(null);

  const porOferta = useMemo(() => {
    const m = new Map();
    painel?.matriculas.filter((x) => x.status === "ATIVA").forEach((x) => m.set(x.oferta.id, x));
    return m;
  }, [painel]);

  const ofertas = useMemo(() => {
    if (!painel) return [];
    const termo = busca.trim().toLowerCase();
    return painel.ofertas.filter((o) => {
      if (filtro === "curso" && o.disciplina.cursoId !== usuario.cursoId) return false;
      if (filtro === "vagas" && !o.possuiVagas) return false;
      if (filtro === "minhas" && !porOferta.has(o.id)) return false;
      return !termo || `${o.disciplina.codigo} ${o.disciplina.nome} ${o.professor.nome}`.toLowerCase().includes(termo);
    });
  }, [painel, filtro, busca, usuario.cursoId, porOferta]);

  async function matricular(oferta, tipo) {
    setOcupado(true);
    try {
      await api.post("/aluno/matriculas", { ofertaId: oferta.id, tipo });
      toast(`Matrícula em ${oferta.disciplina.codigo} confirmada! Cobrança atualizada.`);
      await recarregar();
    } catch (e) {
      toast(e.message, "erro");
      await recarregar();
    } finally {
      setOcupado(false);
    }
  }

  async function confirmarCancelamento() {
    const m = cancelando;
    setCancelando(null);
    try {
      await api.del(`/aluno/matriculas/${m.id}`);
      toast(`Matrícula em ${m.oferta.disciplina.codigo} cancelada.`, "info");
      await recarregar();
    } catch (e) {
      toast(e.message, "erro");
    }
  }

  if (carregando) return <Loading />;
  if (erro) return <main className="page"><div className="alert alert--erro">{erro.message}</div></main>;
  if (!painel.curriculo) {
    return (
      <main className="page">
        <Empty icone="🗓" titulo="Nenhum semestre disponível">A secretaria ainda não abriu matrículas.</Empty>
      </main>
    );
  }

  const { curriculo, cobranca } = painel;
  return (
    <main className="page">
      <div className="page-head">
        <div>
          <span className="eyebrow">Semestre {curriculo.semestre} · {formatarData(curriculo.inicio)} → {formatarData(curriculo.fim)}</span>
          <h1>Olá, <span className="highlight">{usuario.nome.split(" ")[0]}</span>. Monte sua grade.</h1>
          <p>Escolha até 4 disciplinas como 1ª opção e 2 alternativas. Você pode cancelar enquanto o período estiver aberto.</p>
        </div>
        <Badge status={curriculo.status} />
      </div>

      {!curriculo.aceitaMatriculas && (
        <div className="alert">
          {curriculo.status === "MATRICULAS_ENCERRADAS"
            ? "O período de matrículas foi encerrado. Confira abaixo quais disciplinas foram ativadas ou canceladas."
            : "Fora do período de matrículas."}
        </div>
      )}

      <section className="resumo">
        <div className="stack">
          <div className="spread">
            <h2>Sua grade</h2>
            <span className="mono">{painel.obrigatorias.usadas}/{painel.obrigatorias.maximo} obrigatórias · {painel.optativas.usadas}/{painel.optativas.maximo} optativas</span>
          </div>
          <div className="slots">
            <Slots matriculas={painel.matriculas} tipo="OBRIGATORIA" maximo={painel.obrigatorias.maximo}
                   podeCancelar={curriculo.aceitaMatriculas} onCancelar={setCancelando} />
            <Slots matriculas={painel.matriculas} tipo="OPTATIVA" maximo={painel.optativas.maximo}
                   podeCancelar={curriculo.aceitaMatriculas} onCancelar={setCancelando} />
          </div>
          {painel.matriculas.some((m) => m.status === "DISCIPLINA_CANCELADA") && (
            <div className="alert alert--erro">
              Disciplinas canceladas por não atingirem 3 alunos:{" "}
              {painel.matriculas.filter((m) => m.status === "DISCIPLINA_CANCELADA").map((m) => m.oferta.disciplina.codigo).join(", ")}
            </div>
          )}
        </div>

        <aside className="card card--yellow cobranca-card cobranca-card--wide">
          <div>
            <div className="spread">
              <span className="eyebrow" style={{ margin: 0 }}>Sistema de cobranças</span>
              {cobranca && <Badge status={cobranca.status} />}
            </div>
            <span className="cobranca-card__total">{formatarMoeda(cobranca?.valorTotal)}</span>
            <small className="mono">
              {cobranca ? `${cobranca.notificacoes} notificação(ões) recebida(s)` : "aguardando a primeira inscrição"}
            </small>
          </div>
          {cobranca?.itens.length ? (
            <ul className="cobranca-itens">
              {cobranca.itens.map((i) => (
                <li key={i.ofertaId}><span><b className="mono">{i.codigo}</b> {i.disciplina}</span><span>{formatarMoeda(i.valor)}</span></li>
              ))}
            </ul>
          ) : <p>Nenhuma disciplina cobrada ainda neste semestre.</p>}
        </aside>
      </section>

      <section className="stack">
        <div className="toolbar">
          <h2>Disciplinas ofertadas <span className="muted">({ofertas.length})</span></h2>
          <div className="row">
            <div className="chips" role="group" aria-label="Filtros">
              {[["todas", "Todas"], ["curso", "Meu curso"], ["vagas", "Com vagas"], ["minhas", "Na minha grade"]].map(([k, r]) => (
                <button key={k} className="chip" aria-pressed={filtro === k} onClick={() => setFiltro(k)}>{r}</button>
              ))}
            </div>
            <input className="input" placeholder="Buscar disciplina ou professor..." value={busca}
                   onChange={(e) => setBusca(e.target.value)} aria-label="Buscar" />
          </div>
        </div>
        {ofertas.length === 0 ? <Empty titulo="Nada por aqui">Ajuste os filtros para ver mais disciplinas.</Empty> : (
          <div className="grid grid--cards">
            {ofertas.map((o) => (
              <CartaoOferta key={o.id} oferta={o} matricula={porOferta.get(o.id)} painel={painel}
                            onMatricular={matricular} ocupado={ocupado} />
            ))}
          </div>
        )}
      </section>

      {cancelando && (
        <Modal titulo="Cancelar matrícula?" onClose={() => setCancelando(null)}>
          <p>Você vai liberar sua vaga em <b>{cancelando.oferta.disciplina.codigo} — {cancelando.oferta.disciplina.nome}</b>.
            O sistema de cobranças será notificado.</p>
          <div className="form-actions">
            <button className="btn" onClick={() => setCancelando(null)}>Manter</button>
            <button className="btn btn--danger" onClick={confirmarCancelamento}>Cancelar matrícula</button>
          </div>
        </Modal>
      )}
    </main>
  );
}
