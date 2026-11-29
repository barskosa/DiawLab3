import { api } from "../../api/client.js";
import { Badge, Empty, Loading } from "../../components/ui.jsx";
import { useApi } from "../../components/useApi.js";
import { formatarDataHora, formatarMoeda } from "../../utils/format.js";
import "./aluno.css";

export default function HistoricoAluno() {
  const { dados, erro, carregando } = useApi(async () => {
    const [matriculas, cobrancas] = await Promise.all([api.get("/aluno/matriculas"), api.get("/aluno/cobrancas")]);
    return { matriculas, cobrancas };
  });
  if (carregando) return <Loading />;
  if (erro) return <main className="page"><div className="alert alert--erro">{erro.message}</div></main>;

  return (
    <main className="page">
      <div className="page-head">
        <div>
          <span className="eyebrow">Histórico</span>
          <h1>Matrículas & <span className="highlight--pink highlight">cobranças</span></h1>
          <p>Tudo o que você já fez em cada semestre e o que o sistema de cobranças registrou.</p>
        </div>
      </div>

      <section className="stack">
        <h2>Cobranças por semestre</h2>
        {dados.cobrancas.length === 0 ? <Empty titulo="Sem cobranças">Elas aparecem após a primeira inscrição.</Empty> : (
          <div className="grid grid--cards">
            {dados.cobrancas.map((c) => (
              <article key={c.id} className="card cobranca-card">
                <div className="spread"><h3>{c.semestre}</h3><Badge status={c.status} /></div>
                <span className="cobranca-card__total">{formatarMoeda(c.valorTotal)}</span>
                <ul className="cobranca-itens">
                  {c.itens.map((i) => <li key={i.ofertaId}><span><b className="mono">{i.codigo}</b> {i.disciplina}</span><span>{formatarMoeda(i.valor)}</span></li>)}
                </ul>
                <small className="mono">atualizada em {formatarDataHora(c.atualizadaEm)}</small>
              </article>
            ))}
          </div>
        )}
      </section>

      <section className="stack">
        <h2>Todas as matrículas</h2>
        {dados.matriculas.length === 0 ? <Empty titulo="Nenhuma matrícula ainda" /> : (
          <div className="table-wrap">
            <table>
              <thead><tr><th>Semestre</th><th>Disciplina</th><th>Professor</th><th>Tipo</th><th>Situação</th><th>Turma</th><th>Data</th></tr></thead>
              <tbody>
                {dados.matriculas.map((m) => (
                  <tr key={m.id}>
                    <td className="mono">{m.oferta.semestre}</td>
                    <td><b className="mono">{m.oferta.disciplina.codigo}</b> {m.oferta.disciplina.nome}</td>
                    <td>{m.oferta.professor.nome}</td>
                    <td><Badge status={m.tipo} /></td>
                    <td><Badge status={m.status} /></td>
                    <td><Badge status={m.oferta.status} /></td>
                    <td className="mono">{formatarDataHora(m.criadaEm)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </main>
  );
}
