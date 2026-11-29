# Matriz — Sistema de Matrículas

> [!NOTE]
> Projeto em construção para o **Laboratório 03 de DIAW** (Engenharia de Software — PUC Minas).
> A documentação completa será adicionada ao longo do desenvolvimento.

O enunciado da atividade está em [`docs/enunciado-lab03.pdf`](docs/enunciado-lab03.pdf).

## 📖 Histórias de Usuário

Atores: **Aluno**, **Professor**, **Secretaria** e o sistema externo de **Cobranças**.

| ID | Como... | Eu quero... | Para... |
| :-: | :-- | :-- | :-- |
| HU01 | usuário (aluno, professor ou secretaria) | entrar com usuário e senha | acessar somente as funções do meu perfil |
| HU02 | secretaria | cadastrar, editar e remover cursos (nome e créditos) | manter o catálogo de cursos da universidade |
| HU03 | secretaria | cadastrar, editar e remover disciplinas de um curso | compor os cursos com suas disciplinas |
| HU04 | secretaria | cadastrar, editar e remover alunos e professores | manter as informações de quem usa o sistema |
| HU05 | secretaria | gerar o currículo de um semestre, ofertando disciplinas com professor responsável | definir o que pode ser cursado no semestre |
| HU06 | secretaria | abrir e encerrar o período de matrículas de um semestre | controlar quando os alunos podem se matricular |
| HU07 | aluno | ver as disciplinas ofertadas no período aberto, com vagas restantes | escolher onde me matricular |
| HU08 | aluno | me matricular em até 4 disciplinas como 1ª opção (obrigatórias) | garantir minha grade principal |
| HU09 | aluno | me matricular em até 2 disciplinas alternativas (optativas) | complementar minha grade |
| HU10 | aluno | cancelar uma matrícula feita anteriormente durante o período | ajustar minha grade |
| HU11 | universidade | que as inscrições de uma disciplina se encerrem ao atingir 60 alunos | respeitar a capacidade máxima da turma |
| HU12 | universidade | que, no fim do período, só fiquem ativas as disciplinas com pelo menos 3 alunos | cancelar turmas inviáveis |
| HU13 | sistema de cobranças | ser notificado quando um aluno se inscreve no semestre | cobrar o aluno pelas disciplinas daquele semestre |
| HU14 | aluno | consultar a cobrança gerada para o semestre | saber quanto vou pagar |
| HU15 | professor | consultar os alunos matriculados em cada disciplina que leciono | conhecer minhas turmas |

### Critérios de aceitação

- **HU01** — senha validada com hash (BCrypt); credenciais inválidas retornam erro sem revelar qual campo falhou; cada perfil vê apenas o seu menu.
- **HU02/HU03** — curso tem nome e número de créditos; disciplina pertence a um curso e tem código, nome, créditos e valor.
- **HU05** — uma oferta liga disciplina, professor e semestre; não há duas ofertas da mesma disciplina no mesmo semestre.
- **HU06** — matrículas e cancelamentos só são aceitos com o período aberto e dentro das datas de início e fim.
- **HU08/HU09** — no máximo 4 obrigatórias e 2 optativas ativas por aluno e semestre; não é possível se matricular duas vezes na mesma disciplina.
- **HU11** — ao chegar a 60 inscritos a oferta fica **lotada**; se alguém cancelar dentro do período, a vaga reabre.
- **HU12** — ao encerrar o período, ofertas com 3 ou mais alunos ficam **ativas** e as demais **canceladas** (as matrículas delas também).
- **HU13/HU14** — toda inscrição ou cancelamento notifica o sistema de cobranças, que mantém a cobrança do aluno no semestre com os itens e o valor total.
- **HU15** — o professor vê somente as ofertas em que é o responsável.
