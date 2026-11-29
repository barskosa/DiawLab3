const moeda = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });

export const formatarMoeda = (v) => moeda.format(Number(v ?? 0));

export function formatarData(iso) {
  if (!iso) return "—";
  const [a, m, d] = String(iso).slice(0, 10).split("-");
  return `${d}/${m}/${a}`;
}

export function formatarDataHora(iso) {
  if (!iso) return "—";
  return new Date(iso).toLocaleString("pt-BR", { dateStyle: "short", timeStyle: "short" });
}

export const ROTULOS = {
  ABERTA: "Aberta",
  LOTADA: "Lotada",
  ATIVA: "Ativa",
  CANCELADA: "Cancelada",
  DISCIPLINA_CANCELADA: "Disciplina cancelada",
  EM_PREPARACAO: "Em preparação",
  MATRICULAS_ABERTAS: "Matrículas abertas",
  MATRICULAS_ENCERRADAS: "Encerrado",
  OBRIGATORIA: "Obrigatória",
  OPTATIVA: "Optativa",
  PREVIA: "Prévia",
  EMITIDA: "Emitida",
  ALUNO: "Aluno",
  PROFESSOR: "Professor",
  SECRETARIA: "Secretaria",
};

export const rotulo = (s) => ROTULOS[s] ?? s;

export function iniciais(nome = "") {
  const partes = nome.trim().split(/\s+/).filter(Boolean);
  if (partes.length === 0) return "?";
  return (partes[0][0] + (partes.length > 1 ? partes.at(-1)[0] : "")).toUpperCase();
}

const PALETA = ["var(--lime)", "var(--pink)", "var(--yellow)", "var(--mint)", "var(--lilac)", "var(--orange)"];

/** Cor estável por código de disciplina, para os cartões terem identidade visual. */
export function corPara(texto = "") {
  let h = 0;
  for (const c of texto) h = (h * 31 + c.charCodeAt(0)) >>> 0;
  return PALETA[h % PALETA.length];
}

/** Situação do medidor de vagas: ok, alerta (≥ 80%) ou cheio. */
export function nivelOcupacao(inscritos, maximo) {
  if (inscritos >= maximo) return "full";
  if (inscritos / maximo >= 0.8) return "warn";
  return "ok";
}

export function proximoSemestre(hoje = new Date()) {
  const ano = hoje.getFullYear();
  return hoje.getMonth() < 6 ? `${ano}/2` : `${ano + 1}/1`;
}
