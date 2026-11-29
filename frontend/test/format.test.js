import { test } from "node:test";
import assert from "node:assert/strict";
import { corPara, formatarData, formatarMoeda, iniciais, nivelOcupacao, proximoSemestre, rotulo } from "../src/utils/format.js";

test("formata moeda em reais", () => {
  assert.equal(formatarMoeda(1330).replace(/\s/g, " "), "R$ 1.330,00");
  assert.equal(formatarMoeda(null).replace(/\s/g, " "), "R$ 0,00");
});

test("formata datas ISO sem fuso", () => {
  assert.equal(formatarData("2027-01-05"), "05/01/2027");
  assert.equal(formatarData(null), "—");
});

test("gera iniciais do nome", () => {
  assert.equal(iniciais("João Pedro Santos"), "JS");
  assert.equal(iniciais("Ana"), "A");
  assert.equal(iniciais(""), "?");
});

test("classifica a ocupação das vagas", () => {
  assert.equal(nivelOcupacao(10, 60), "ok");
  assert.equal(nivelOcupacao(48, 60), "warn");
  assert.equal(nivelOcupacao(60, 60), "full");
});

test("cor por código é estável", () => {
  assert.equal(corPara("ES101"), corPara("ES101"));
});

test("rótulos legíveis e próximo semestre", () => {
  assert.equal(rotulo("LOTADA"), "Lotada");
  assert.equal(rotulo("X"), "X");
  assert.equal(proximoSemestre(new Date(2026, 10, 29)), "2027/1");
  assert.equal(proximoSemestre(new Date(2027, 2, 1)), "2027/2");
});
