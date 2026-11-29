import { Link } from "react-router-dom";
import { api } from "../../api/client.js";
import { Badge, Empty, Loading, Meter, Stat } from "../../components/ui.jsx";
import { useApi } from "../../components/useApi.js";
import { corPara, formatarData, formatarMoeda } from "../../utils/format.js";

export default function Visao() {
  const { dados, carregando } = useApi(async () => {
    const [usuarios, cursos, disciplinas, curriculos, cobrancas] = await Promise.all([
      api.get("/usuarios"), api.get("/cursos"), api.get("/disciplinas"), api.get("/curriculos"), api.get("/cobrancas"),
    ]);
    const atual = curriculos.find((c) => c.status === "MATRICULAS_ABERTAS") ?? curriculos[0];
    const ofertas = atual ? await api.get(`/curriculos/${atual.id}/ofertas`) : [];
    return { usuarios, cursos, disciplinas, curriculos, cobrancas, atual, ofertas };
  });
  if (carregando) return <Loading />;
  const { usuarios, cursos, disciplinas, atual, ofertas, cobrancas } = dados;
  const conta = (p) => usuarios.filter((u) => u.perfil === p).length;
  const emRisco = ofertas.filter((o) => o.inscritos < o.minimo && o.status === "ABERTA");
  const lotadas = ofertas.filter((o) => o.status === "LOTADA");
  const inscricoes = ofertas.reduce((s, o) => s + o.inscritos, 0);
  const faturamento = cobrancas.filter((c) => c.semestre === atual?.semestre).reduce((s, c) => s + Number(c.valorTotal), 0);

  return (
    <main className="page">
      <div className="page-head">
        <div>
          <span className="eyebrow">Secretaria acadêmica</span>
          <h1>Visão <span className="highlight">geral</span></h1>
          <p>Acompanhe o semestre corrente, as disciplinas em risco de cancelamento e as turmas lotadas.</p>
        </div>
        <Link className="btn btn--ink" to="/secretaria/curriculos">Gerenciar semestres →</Link>
      </div>

      <div className="grid grid--stats">
        <Stat valor={conta("ALUNO")} rotulo="alunos" cor="lime" />
        <Stat valor={conta("PROFESSOR")} rotulo="professores" cor="pink" />
        <Stat valor={cursos.length} rotulo="cursos" cor="yellow" />
        <Stat valor={disciplinas.length} rotulo="disciplinas" />
      </div>

      {!atual ? <Empty titulo="Nenhum semestre criado" /> : (
        <section className="card card--ink stack">
          <div className="spread">
            <div>
              <span className="eyebrow" style={{ color: "var(--lime)" }}>Semestre em destaque</span>
              <h2 className="mono" style={{ fontSize: "2.6rem" }}>{atual.semestre}</h2>
              <p>{formatarData(atual.inicio)} → {formatarData(atual.fim)}</p>
            </div>
            <Badge status={atual.status} />
          </div>
          <div className="grid grid--stats">
            <div className="stat"><span className="stat__value" style={{ color: "var(--lime)" }}>{ofertas.length}</span><span className="stat__label">ofertas</span></div>
            <div className="stat"><span className="stat__value" style={{ color: "var(--pink)" }}>{inscricoes}</span><span className="stat__label">inscrições</span></div>
            <div className="stat"><span className="stat__value" style={{ color: "var(--orange)" }}>{lotadas.length}</span><span className="stat__label">lotadas</span></div>
            <div className="stat"><span className="stat__value" style={{ color: "var(--yellow)" }}>{formatarMoeda(faturamento)}</span><span className="stat__label">em cobranças</span></div>
          </div>
        </section>
      )}

      <div className="grid grid--2">
        <section className="stack">
          <h2>⚠ Abaixo do mínimo <span className="muted">({emRisco.length})</span></h2>
          {emRisco.length === 0 ? <Empty titulo="Todas as ofertas atingiram 3 alunos" /> : emRisco.map((o) => (
            <div key={o.id} className="card card--flat stack" style={{ borderLeft: `14px solid ${corPara(o.disciplina.codigo)}` }}>
              <div className="spread"><b>{o.disciplina.codigo} · {o.disciplina.nome}</b><small>{o.professor.nome}</small></div>
              <Meter inscritos={o.inscritos} maximo={o.maximo} minimo={o.minimo} />
            </div>
          ))}
        </section>
        <section className="stack">
          <h2>🔥 Turmas lotadas <span className="muted">({lotadas.length})</span></h2>
          {lotadas.length === 0 ? <Empty titulo="Nenhuma turma atingiu 60 alunos" /> : lotadas.map((o) => (
            <div key={o.id} className="card card--flat stack" style={{ borderLeft: "14px solid var(--orange)" }}>
              <div className="spread"><b>{o.disciplina.codigo} · {o.disciplina.nome}</b><Badge status="LOTADA" /></div>
              <Meter inscritos={o.inscritos} maximo={o.maximo} minimo={o.minimo} />
            </div>
          ))}
        </section>
      </div>
    </main>
  );
}
