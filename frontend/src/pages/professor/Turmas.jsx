import { useMemo, useState } from "react";
import { api } from "../../api/client.js";
import { useAuth } from "../../auth/AuthContext.jsx";
import { Badge, Empty, Loading, Meter } from "../../components/ui.jsx";
import { useApi } from "../../components/useApi.js";
import { corPara, formatarDataHora } from "../../utils/format.js";
import "./professor.css";

function baixarCsv(oferta, alunos) {
  const linhas = [["Matrícula", "Nome", "E-mail", "Curso", "Tipo"],
    ...alunos.map((a) => [a.matricula, a.nome, a.email ?? "", a.curso ?? "", a.tipo])];
  const csv = linhas.map((l) => l.map((c) => `"${String(c).replaceAll('"', '""')}"`).join(";")).join("\n");
  const url = URL.createObjectURL(new Blob(["﻿" + csv], { type: "text/csv;charset=utf-8" }));
  const a = Object.assign(document.createElement("a"), { href: url, download: `${oferta.disciplina.codigo}-${oferta.semestre.replace("/", "-")}.csv` });
  a.click();
  URL.revokeObjectURL(url);
}

export default function Turmas() {
  const { usuario } = useAuth();
  const { dados: ofertas, erro, carregando } = useApi(() => api.get("/professor/ofertas"));
  const [escolhida, setEscolhida] = useState(null);
  const selecionada = escolhida ?? ofertas?.find((o) => o.inscritos > 0) ?? null;
  const setSelecionada = setEscolhida;
  const alunos = useApi(() => (selecionada ? api.get(`/professor/ofertas/${selecionada.id}/alunos`) : Promise.resolve([])), [selecionada?.id]);

  const porSemestre = useMemo(() => {
    const g = new Map();
    (ofertas ?? []).forEach((o) => g.set(o.semestre, [...(g.get(o.semestre) ?? []), o]));
    return [...g.entries()];
  }, [ofertas]);

  if (carregando) return <Loading />;
  if (erro) return <main className="page"><div className="alert alert--erro">{erro.message}</div></main>;
  const total = ofertas.reduce((s, o) => s + o.inscritos, 0);

  return (
    <main className="page">
      <div className="page-head">
        <div>
          <span className="eyebrow">Área do professor</span>
          <h1>Suas <span className="highlight--pink highlight">turmas</span>, {usuario.nome.split(" ")[0]}.</h1>
          <p>Selecione uma disciplina para ver os alunos matriculados.</p>
        </div>
        <div className="row">
          <div className="card card--lime stat card--flat"><span className="stat__value">{ofertas.length}</span><span className="stat__label">disciplinas</span></div>
          <div className="card card--pink stat card--flat"><span className="stat__value">{total}</span><span className="stat__label">alunos</span></div>
        </div>
      </div>

      {ofertas.length === 0 ? <Empty titulo="Nenhuma disciplina atribuída">A secretaria ainda não ofertou disciplinas sob sua responsabilidade.</Empty> : (
        <div className="turmas">
          <div className="stack">
            {porSemestre.map(([semestre, lista]) => (
              <section key={semestre} className="stack">
                <span className="eyebrow">Semestre {semestre}</span>
                {lista.map((o) => (
                  <button key={o.id} className={`card turma${selecionada?.id === o.id ? " turma--ativa" : ""}`}
                          onClick={() => setSelecionada(o)}>
                    <span className="turma__codigo" style={{ background: corPara(o.disciplina.codigo) }}>{o.disciplina.codigo}</span>
                    <span className="turma__info">
                      <b>{o.disciplina.nome}</b>
                      <Meter inscritos={o.inscritos} maximo={o.maximo} minimo={o.minimo} />
                    </span>
                    <Badge status={o.status} />
                  </button>
                ))}
              </section>
            ))}
          </div>

          <section className="card turma-detalhe">
            {!selecionada ? (
              <Empty icone="←" titulo="Escolha uma disciplina">A lista de alunos aparece aqui.</Empty>
            ) : (
              <div className="stack">
                <div className="spread">
                  <div>
                    <span className="eyebrow">{selecionada.semestre} · {selecionada.disciplina.codigo}</span>
                    <h2>{selecionada.disciplina.nome}</h2>
                  </div>
                  <button className="btn btn--sm btn--lime" disabled={!alunos.dados?.length}
                          onClick={() => baixarCsv(selecionada, alunos.dados)}>⬇ Baixar CSV</button>
                </div>
                {alunos.carregando ? <Loading /> : alunos.dados?.length === 0 ? (
                  <Empty titulo="Nenhum aluno matriculado" />
                ) : (
                  <div className="table-wrap">
                    <table>
                      <thead><tr><th>#</th><th>Matrícula</th><th>Aluno</th><th>Curso</th><th>Tipo</th><th>Inscrito em</th></tr></thead>
                      <tbody>
                        {alunos.dados?.map((a, i) => (
                          <tr key={a.id}>
                            <td className="mono">{String(i + 1).padStart(2, "0")}</td>
                            <td className="mono">{a.matricula}</td>
                            <td><b>{a.nome}</b>{a.email && <><br /><small className="muted">{a.email}</small></>}</td>
                            <td>{a.curso}</td>
                            <td><Badge status={a.tipo} /></td>
                            <td className="mono">{formatarDataHora(a.matriculadoEm)}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            )}
          </section>
        </div>
      )}
    </main>
  );
}
