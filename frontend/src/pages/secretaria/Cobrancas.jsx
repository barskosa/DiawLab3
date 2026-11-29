import { useState } from "react";
import { api } from "../../api/client.js";
import { Badge, Empty, Loading, Stat } from "../../components/ui.jsx";
import { useApi } from "../../components/useApi.js";
import { formatarDataHora, formatarMoeda } from "../../utils/format.js";

export default function Cobrancas() {
  const { dados, carregando } = useApi(() => api.get("/cobrancas"));
  const [semestre, setSemestre] = useState("");
  if (carregando) return <Loading />;
  const semestres = [...new Set(dados.map((c) => c.semestre))];
  const filtro = semestre || semestres[0];
  const lista = dados.filter((c) => c.semestre === filtro);
  const total = lista.reduce((s, c) => s + Number(c.valorTotal), 0);

  return (
    <main className="page">
      <div className="page-head">
        <div>
          <span className="eyebrow">Integração · sistema de cobranças</span>
          <h1>Cobranças <span className="highlight--pink highlight">notificadas</span></h1>
          <p>A cada inscrição ou cancelamento o sistema de matrículas notifica o sistema de cobranças. No encerramento do período a cobrança é emitida.</p>
        </div>
      </div>
      <div className="chips">
        {semestres.map((s) => <button key={s} className="chip mono" aria-pressed={filtro === s} onClick={() => setSemestre(s)}>{s}</button>)}
      </div>
      <div className="grid grid--stats">
        <Stat valor={lista.length} rotulo="alunos cobrados" cor="lime" />
        <Stat valor={formatarMoeda(total)} rotulo="valor total" cor="yellow" />
        <Stat valor={lista.filter((c) => c.status === "EMITIDA").length} rotulo="emitidas" cor="pink" />
      </div>
      {lista.length === 0 ? <Empty titulo="Nenhuma cobrança" /> : (
        <div className="table-wrap">
          <table>
            <thead><tr><th>Aluno</th><th>Matrícula</th><th>Disciplinas</th><th className="num">Notificações</th><th>Status</th><th>Atualizada</th><th className="num">Total</th></tr></thead>
            <tbody>
              {lista.map((c) => (
                <tr key={c.id}>
                  <td><b>{c.aluno.nome}</b></td>
                  <td className="mono">{c.matricula}</td>
                  <td className="mono">{c.itens.map((i) => i.codigo).join(", ") || "—"}</td>
                  <td className="num">{c.notificacoes}</td>
                  <td><Badge status={c.status} /></td>
                  <td className="mono">{formatarDataHora(c.atualizadaEm)}</td>
                  <td className="num"><b>{formatarMoeda(c.valorTotal)}</b></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </main>
  );
}
