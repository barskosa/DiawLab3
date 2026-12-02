<!-- README baseado no template da disciplina: https://github.com/joaopauloaramuni/desenvolvimento-e-integracao-de-aplicacoes-web/blob/main/TEMPLATES/template_README.md -->

---

# 🎓 Matriz — Sistema de Matrículas 👨‍💻

> [!NOTE]
> Sistema web de matrículas universitárias: a secretaria gera o currículo do semestre, os alunos montam a grade **(4 obrigatórias + 2 optativas)** com vagas em tempo real, os professores consultam suas turmas e o **sistema de cobranças é notificado a cada inscrição**.
> Laboratório 03 de **Desenvolvimento e Integração de Aplicações Web (DIAW)** — Engenharia de Software, PUC Minas.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        O <b>Matriz</b> informatiza o processo de matrícula de uma universidade. A <i>secretaria</i> mantém cursos, disciplinas, alunos e professores, gera o <b>currículo de cada semestre</b> ofertando disciplinas com seus professores e controla o <b>período de matrículas</b>. Durante o período, o <i>aluno</i> se matricula em até <b>4 disciplinas de 1ª opção</b> e <b>2 alternativas</b>, podendo cancelar; ao atingir <b>60 alunos</b> as inscrições da disciplina são encerradas. No fim do período, só ficam <b>ativas</b> as disciplinas com pelo menos <b>3 alunos</b> — as demais são <b>canceladas</b>. Cada inscrição notifica o <b>sistema de cobranças</b>, e o <i>professor</i> consulta os alunos matriculados em cada disciplina. Todos os usuários entram com <b>usuário e senha</b>. O projeto usa <b>Spring Boot 4 (Java 25)</b>, <b>React + Vite</b> e <b>MongoDB Atlas</b>, com modelos UML versionados e alinhados ao código.
      </div>
    </td>
    <td>
      <div>
        <img src="docs/images/logo.svg" alt="Logo do Matriz" width="120px"/>
      </div>
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

[![CI](https://img.shields.io/github/actions/workflow/status/barskosa/DiawLab3/ci.yml?branch=main&style=for-the-badge&label=CI&labelColor=111111)](https://github.com/barskosa/DiawLab3/actions/workflows/ci.yml)
[![Versão](https://img.shields.io/badge/Versão-v1.0.0-c6ff3d?style=for-the-badge&labelColor=111111)](#)
![Java](https://img.shields.io/badge/Java-25-ff4fd8?style=for-the-badge&logo=openjdk&logoColor=white&labelColor=111111)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.10-ff4fd8?style=for-the-badge&logo=springboot&logoColor=white&labelColor=111111)
![Maven](https://img.shields.io/badge/Maven-3.9-ff4fd8?style=for-the-badge&logo=apachemaven&logoColor=white&labelColor=111111)
![React](https://img.shields.io/badge/React-19-3d5afe?style=for-the-badge&logo=react&logoColor=white&labelColor=111111)
![Vite](https://img.shields.io/badge/Vite-7-3d5afe?style=for-the-badge&logo=vite&logoColor=white&labelColor=111111)
![MongoDB](https://img.shields.io/badge/MongoDB_Atlas-8.0-c6ff3d?style=for-the-badge&logo=mongodb&logoColor=white&labelColor=111111)
![Testes](https://img.shields.io/badge/testes-27_passando-c6ff3d?style=for-the-badge&labelColor=111111)
[![Licença](https://img.shields.io/badge/Licença-MIT-ffd23f?style=for-the-badge&labelColor=111111)](#-licença)

✅ **Concluído** — todas as histórias de usuário implementadas, testadas e documentadas. A cada push, o **GitHub Actions** executa os testes do back-end (com MongoDB real via Testcontainers) e do front-end.

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Histórias de Usuário](#-histórias-de-usuário)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
  - [Diagramas UML](#diagramas-uml)
  - [Versões dos modelos](#versões-dos-modelos)
  - [API REST](#api-rest)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#-variáveis-de-ambiente)
  - [Configuração do MongoDB Atlas](#-configuração-do-mongodb-atlas)
  - [Instalação de Dependências](#-instalação-de-dependências)
  - [Como Executar a Aplicação](#-como-executar-a-aplicação)
  - [Execução com Docker Compose](#-execução-local-completa-com-docker-compose)
  - [Contas de demonstração](#-contas-de-demonstração)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
* 💾 **Repositório:** <https://github.com/barskosa/DiawLab3>
* 📄 **Enunciado:** [`docs/enunciado-lab03.pdf`](docs/enunciado-lab03.pdf)
* 🧩 **Modelos UML (todas as versões):** [`docs/uml`](docs/uml)
* 🔁 **Histórico de modelagem v1 → v2 e alinhamento com o código:** [`docs/MODELAGEM.md`](docs/MODELAGEM.md)
* 🚀 **Aplicação publicada (Render + MongoDB Atlas):** <https://matriz-lab3.onrender.com> — use as [contas de demonstração](#-contas-de-demonstração); o primeiro acesso pode levar ~1 min (plano gratuito)
* 🌐 **Aplicação local:** <http://localhost:5173> (Vite) · <http://localhost:3000> (Docker Compose)

---

## 📝 Sobre o Projeto

**Por que existe?** A universidade precisa substituir um processo manual de matrículas por um sistema que garanta, automaticamente, as regras do semestre: limite de disciplinas por aluno, capacidade das turmas, mínimo de alunos para uma disciplina acontecer e a cobrança correta de cada aluno.

**Que problema resolve?**
- Para o **aluno**, montar a grade sem fila, vendo vagas em tempo real e o valor da cobrança a cada escolha.
- Para a **secretaria**, gerar o currículo, abrir/encerrar o período e saber de imediato quais disciplinas estão lotadas ou em risco de cancelamento.
- Para o **professor**, saber quem está matriculado em cada disciplina (com exportação CSV).
- Para o **sistema de cobranças**, receber notificações confiáveis de cada inscrição.

**Contexto:** projeto acadêmico do Laboratório 03 de DIAW (5 pontos), desenvolvido com a stack exigida (Java 25, Spring Boot 4.0.x, Maven, React + Vite, MongoDB Atlas, login obrigatório), seguindo o processo **análise → projeto estrutural → autenticação → protótipo → correção dos diagramas**.

---

## ✨ Funcionalidades Principais

- 🔐 **Login obrigatório** para aluno, professor e secretaria, com senha em **BCrypt** e **JWT** (stateless); cada perfil acessa apenas a sua área (protegido no back-end).
- 🏫 **Cursos e disciplinas:** CRUD completo (curso com nome e créditos; disciplina com código, créditos, valor e curso).
- 👥 **Pessoas:** cadastro de alunos (matrícula + curso), professores (departamento) e equipe da secretaria.
- 🗓️ **Currículo semestral:** geração por semestre (`AAAA/1` ou `AAAA/2`), oferta de disciplinas com professor responsável, troca de professor e remoção de ofertas sem inscritos.
- ⏱️ **Período de matrículas:** abertura com datas de início/fim; matrículas e cancelamentos só são aceitos com o período aberto e dentro das datas.
- 🧮 **Grade 4 + 2:** até 4 disciplinas obrigatórias (1ª opção) e 2 optativas (alternativas) por semestre, sem duplicidade.
- 🔥 **Limite de 60 alunos:** ao atingir 60 a oferta fica **LOTADA** e as inscrições se encerram; um cancelamento reabre a vaga. Protegido contra inscrições simultâneas (bloqueio otimista).
- ✅ **Encerramento do período:** manual pela secretaria ou **automático** quando a data de fim passa — disciplinas com ≥ 3 alunos ficam **ATIVAS** e as demais **CANCELADAS** (junto com as matrículas).
- 💸 **Integração com o sistema de cobranças:** cada inscrição/cancelamento envia uma notificação; a cobrança fica **PRÉVIA** durante o período e é **EMITIDA** no encerramento só com as disciplinas que vão ocorrer.
- 👩‍🏫 **Turmas do professor:** lista de alunos por disciplina, com exportação **CSV**.
- 📊 **Visão geral da secretaria:** totais, inscrições do semestre, turmas lotadas e disciplinas abaixo do mínimo.
- 🎨 **Design neo-brutalista** responsivo, com feedback imediato (toasts, medidores de vagas, confirmações).

---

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

| HU | Critérios | Implementação |
| :-: | :-- | :-- |
| HU01 | Senha validada com hash BCrypt; credenciais inválidas retornam **401** sem revelar qual campo falhou; rotas de outro perfil retornam **403**; sem token, **401**. | `AuthService`, `SecurityConfig` |
| HU02 / HU03 | Curso tem nome (único) e créditos; disciplina tem código (único), nome, créditos, valor e pertence a um curso. Não é possível excluir curso com disciplinas/alunos nem disciplina já ofertada. | `CursoService`, `DisciplinaService` |
| HU04 | Login único; aluno exige matrícula e curso; senha opcional na edição; não é possível excluir aluno com matrícula ativa nem professor com ofertas. | `UsuarioService` |
| HU05 | Uma oferta liga disciplina, professor e semestre; a mesma disciplina não pode ser ofertada duas vezes no semestre. | `CurriculoService.adicionarOferta` |
| HU06 | Só um semestre com matrículas abertas por vez; não abre sem ofertas; matrículas e cancelamentos só dentro das datas; encerramento automático após a data de fim. | `Curriculo`, `EncerramentoAgendado` |
| HU07 | O aluno vê cada oferta com professor, créditos, valor, inscritos/60 e o mínimo de 3. | `MatriculaService.painel` |
| HU08 / HU09 | No máximo 4 obrigatórias e 2 optativas **ativas** por semestre; sem matrícula duplicada (índice único parcial no MongoDB). | `Aluno.validarNovaMatricula` |
| HU10 | Cancelamento apenas pelo dono da matrícula e dentro do período; libera a vaga e atualiza a cobrança. | `MatriculaService.cancelar` |
| HU11 | Ao chegar a 60 inscritos a oferta fica **LOTADA**; um cancelamento a reabre. Inscrições simultâneas não ultrapassam 60. | `Oferta`, `AtualizadorOferta` |
| HU12 | Ao encerrar: ≥ 3 alunos → **ATIVA**; < 3 → **CANCELADA** e suas matrículas → **DISCIPLINA_CANCELADA**. | `CurriculoService.encerrarMatriculas` |
| HU13 / HU14 | Toda inscrição/cancelamento notifica o sistema de cobranças, que mantém **uma cobrança por aluno e semestre** com itens e total; status **PRÉVIA** → **EMITIDA** no encerramento. | `CobrancaService`, `SistemaCobrancas` |
| HU15 | O professor vê apenas as ofertas em que é responsável e a lista de alunos com matrícula ativa. | `TurmaService` |

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end

* **Biblioteca:** React 19
* **Roteamento:** React Router 7
* **Linguagem:** JavaScript (ES2023) + JSX
* **Estilização:** CSS puro com design tokens (neo-brutalismo), fontes Space Grotesk e JetBrains Mono (`@fontsource`, sem CDN)
* **Gerenciamento de Estado:** Context API (`AuthContext`) + hooks
* **Build Tool:** Vite 7

### 🖥️ Back-end

* **Linguagem/Runtime:** Java 25 (JDK 25)
* **Framework:** Spring Boot 4.0.10 (Spring MVC, Validation)
* **Build e dependências:** Apache Maven (com Maven Wrapper)
* **Banco de Dados:** MongoDB Atlas (MongoDB 8)
* **Acesso a dados:** Spring Data MongoDB (repositórios, índices únicos, `@Version`)
* **Autenticação:** Spring Security 7 + OAuth2 Resource Server (JWT HS256) + BCrypt

### ⚙️ Infraestrutura & DevOps

* **Containerização:** Docker e Docker Compose (MongoDB + API + Nginx)
* **Testes:** JUnit 5, Spring MockMvc, Testcontainers (MongoDB real), `node:test`
* **CI:** GitHub Actions (`.github/workflows/ci.yml`) — testes e build do back-end e do front-end
* **Modelagem:** PlantUML (fontes `.puml` + imagens `.svg` versionadas)

---

## 🏗 Arquitetura

O sistema é uma aplicação **cliente-servidor em camadas**:

- **Front-end (SPA React + Vite):** páginas por perfil (`pages/aluno`, `pages/professor`, `pages/secretaria`), componentes reutilizáveis e um cliente HTTP (`api/client.js`) que envia o JWT em `Authorization: Bearer`. Em desenvolvimento o Vite faz *proxy* de `/api` para o Spring Boot; em produção o Nginx faz o mesmo papel.
- **Back-end (Spring Boot, monólito em camadas):**
  - `controller` — endpoints REST (`/api/**`), validação com Bean Validation e autorização por perfil (`@PreAuthorize` / regras por rota).
  - `service` — casos de uso (matricular, cancelar, encerrar período, gerar currículo...).
  - `model` — **domínio rico**: as regras ficam nas entidades (`Aluno.validarNovaMatricula`, `Oferta.registrarInscricao`, `Oferta.consolidar`, `Curriculo.aceitaMatriculas`...), o que permite testá-las sem banco.
  - `repository` — Spring Data MongoDB.
  - `integracao` — **porta** `SistemaCobrancas` e o adaptador `SistemaCobrancasLocal` (padrão *Ports & Adapters*): o sistema de cobranças é externo e pode ser trocado sem alterar as regras de matrícula.
  - `security` / `config` — emissão de JWT, cadeia de filtros, CORS e o agendamento do encerramento automático.
- **Banco (MongoDB Atlas):** coleções `usuarios` (herança com `_class`), `cursos`, `disciplinas`, `curriculos`, `ofertas`, `matriculas` e `cobrancas`, com índices únicos (login, código, disciplina por semestre, matrícula ativa por aluno/oferta).

**Padrões e decisões:** Repository, Service Layer, DTOs (records), Domain Model, Ports & Adapters, Optimistic Locking (`@Version`) para a capacidade de 60 alunos, índice único **parcial** para impedir matrícula ativa duplicada e API **stateless** com JWT.
**Trade-off:** sem transações multi-documento (para funcionar também em MongoDB *standalone*); a consistência entre oferta e matrícula é mantida por bloqueio otimista e compensação (a vaga é devolvida se a matrícula falhar).

### Diagramas UML

Versão atual (**v2**, corrigida conforme a implementação). Clique para ampliar.

| Casos de Uso | Classes do Domínio |
| :---: | :---: |
| <a href="docs/uml/v2/casos-de-uso.svg"><img src="docs/uml/v2/casos-de-uso.svg" alt="Diagrama de casos de uso" width="420"></a> | <a href="docs/uml/v2/classes.svg"><img src="docs/uml/v2/classes.svg" alt="Diagrama de classes" width="420"></a> |
| **Classes por Camada** | **Componentes (Arquitetura)** |
| <a href="docs/uml/v2/classes-camadas.svg"><img src="docs/uml/v2/classes-camadas.svg" alt="Classes por camada" width="420"></a> | <a href="docs/uml/v2/componentes.svg"><img src="docs/uml/v2/componentes.svg" alt="Diagrama de componentes" width="420"></a> |
| **Pacotes** | **Sequência — Matrícula** |
| <a href="docs/uml/v2/pacotes.svg"><img src="docs/uml/v2/pacotes.svg" alt="Diagrama de pacotes" width="420"></a> | <a href="docs/uml/v2/sequencia-matricula.svg"><img src="docs/uml/v2/sequencia-matricula.svg" alt="Sequência de matrícula" width="420"></a> |
| **Sequência — Login** | **Sequência — Encerramento do período** |
| <a href="docs/uml/v2/sequencia-login.svg"><img src="docs/uml/v2/sequencia-login.svg" alt="Sequência de login" width="420"></a> | <a href="docs/uml/v2/sequencia-encerramento.svg"><img src="docs/uml/v2/sequencia-encerramento.svg" alt="Sequência de encerramento" width="420"></a> |

### Versões dos modelos

| Versão | Conteúdo | Arquivos |
| :-: | :-- | :-- |
| **v1** | Modelo de análise (casos de uso) e projeto estrutural inicial (classes e pacotes) | [`docs/uml/v1`](docs/uml/v1) |
| **v2** | Correção após implementação e feedback: classe `Oferta`, status de oferta/matrícula/currículo, `PeriodoMatricula`, porta de cobranças, controle de concorrência, sequências e componentes | [`docs/uml/v2`](docs/uml/v2) |

As mudanças, seus motivos e a tabela **classe do diagrama ↔ arquivo do código ↔ teste** estão em [`docs/MODELAGEM.md`](docs/MODELAGEM.md).

### API REST

Todas as rotas (exceto o login) exigem `Authorization: Bearer <token>`.

| Método | Rota | Perfil | Descrição |
| :-- | :-- | :-- | :-- |
| `POST` | `/api/auth/login` | público | Login com `{login, senha}` → `{token, expiraEm, usuario}` |
| `GET` | `/api/auth/me` | todos | Usuário autenticado |
| `GET` | `/api/cursos` · `/api/disciplinas?cursoId=` | todos | Catálogo |
| `POST/PUT/DELETE` | `/api/cursos[/{id}]` · `/api/disciplinas[/{id}]` | secretaria | Manutenção do catálogo |
| `GET/POST/PUT/DELETE` | `/api/usuarios[/{id}]?perfil=` | secretaria | Alunos, professores e secretaria |
| `GET/POST` | `/api/curriculos` | todos / secretaria | Listar / gerar currículo do semestre |
| `PUT` | `/api/curriculos/{id}/periodo` | secretaria | Alterar datas do período |
| `POST` | `/api/curriculos/{id}/abrir` · `/encerrar` | secretaria | Abrir / encerrar matrículas |
| `GET/POST` | `/api/curriculos/{id}/ofertas` | todos / secretaria | Ofertas do semestre |
| `PUT/DELETE` | `/api/curriculos/{id}/ofertas/{ofertaId}[/professor]` | secretaria | Trocar professor / remover oferta |
| `GET` | `/api/aluno/painel` | aluno | Semestre, ofertas, grade, limites e cobrança |
| `GET/POST` | `/api/aluno/matriculas` | aluno | Histórico / matricular `{ofertaId, tipo}` |
| `DELETE` | `/api/aluno/matriculas/{id}` | aluno | Cancelar matrícula |
| `GET` | `/api/aluno/cobrancas` | aluno | Cobranças do aluno |
| `GET` | `/api/professor/ofertas` · `/{ofertaId}/alunos` | professor | Turmas e alunos matriculados |
| `GET` | `/api/cobrancas` | secretaria | Todas as cobranças notificadas |

Erros seguem o formato `{"mensagem": "...", "campos": {"campo": "erro"}}` — **400** validação, **401** não autenticado, **403** perfil sem acesso, **404** não encontrado, **409** conflito, **422** regra de negócio.

---

## 🔧 Instalação e Execução

### Pré-requisitos

* **Java JDK 25** (back-end) — o Maven Wrapper (`./mvnw`) baixa o Maven automaticamente
* **Node.js 20.19+** (ou 22 LTS) e **npm** (front-end — exigência do Vite 7)
* Uma conta no **MongoDB Atlas** (ou Docker para um MongoDB local)
* **Docker** (opcional — para o Docker Compose e para os testes de integração com Testcontainers)

---

### 🔑 Variáveis de Ambiente

#### 1 Back-end (Spring Boot)

Defina como variáveis do sistema **ou** copie `backend/.env.example` para `backend/.env` (ignorado pelo Git).

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | String de conexão do MongoDB Atlas | `mongodb+srv://usuario:senha@cluster0.xxxxx.mongodb.net/` |
| `MONGODB_DATABASE` | Nome do banco | `matriz` |
| `JWT_SECRET` | Segredo HMAC do JWT (**mínimo 32 caracteres**) | `uma-frase-longa-e-aleatoria-com-32+chars` |
| `JWT_EXPIRATION_MINUTES` | Validade do token | `480` |
| `CORS_ALLOWED_ORIGINS` | Origens extras permitidas, só necessário se o front for publicado em **outro domínio** (via proxy do Vite/Nginx já é mesma origem) | `https://matriz-web.vercel.app` |
| `SEED_ENABLED` | Popular dados de demonstração quando o banco estiver vazio | `true` |
| `PORT` | Porta HTTP da API | `8080` |

#### 2 Front-end (React, Vite)

Copie `frontend/.env.example` para `frontend/.env.local` se precisar mudar a URL da API.

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `VITE_API_URL` | URL base da API (padrão `/api`, via proxy do Vite) | `https://minha-api.onrender.com/api` |
| `API_PROXY_TARGET` | Variável do shell (não vai para o bundle): alvo do proxy `/api` do Vite em desenvolvimento | `http://127.0.0.1:8080` |

---

### 🍃 Configuração do MongoDB Atlas

1. Crie um cluster gratuito (M0) em <https://cloud.mongodb.com>.
2. Em **Database Access**, crie um usuário com senha.
3. Em **Network Access**, libere o seu IP (ou `0.0.0.0/0` para testes).
4. Em **Connect → Drivers**, copie a *connection string* e coloque em `MONGODB_URI`.
5. Ao iniciar, a API cria as coleções e índices e, com `SEED_ENABLED=true`, popula dados de demonstração.

---

### 📦 Instalação de Dependências

```bash
git clone https://github.com/barskosa/DiawLab3.git
cd DiawLab3
```

#### Front-end (React)

```bash
cd frontend
npm install
cd ..
```

#### Back-end (Spring Boot)

```bash
cd backend
./mvnw clean install -DskipTests
cd ..
```

---

### ⚡ Como Executar a Aplicação

#### Terminal 1: Back-end (Spring Boot)

```bash
cd backend
export MONGODB_URI="mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/"
./mvnw spring-boot:run
```
🚀 *API disponível em **http://localhost:8080**.*

> 💡 Sem Atlas? Suba um MongoDB local com `docker run -d -p 27017:27017 mongo:8.0` e rode sem definir `MONGODB_URI`.

#### Terminal 2: Front-end (React, Vite)

```bash
cd frontend
npm run dev
```
🎨 *Front-end disponível em **http://localhost:5173**.*

---

#### 🐳 Execução Local Completa com Docker Compose

Sobe **MongoDB + API + front-end (Nginx)**:

```bash
docker compose up --build -d
```

- Front-end: <http://localhost:3000> · API: <http://localhost:8080>
- Para usar o **Atlas** em vez do Mongo local, crie um `.env` na raiz (veja `.env.example`) com `MONGODB_URI`.
- Para parar: `docker compose down` (use `-v` para apagar os dados locais).

---

#### 🔑 Contas de demonstração

Criadas automaticamente quando o banco está vazio (`SEED_ENABLED=true`). Na tela de login há botões que preenchem cada conta.

| Perfil | Usuário | Senha | O que ver |
| :-- | :-- | :-- | :-- |
| 🏛️ Secretaria | `secretaria` | `secretaria123` | Visão geral, currículos, abrir/encerrar período, cadastros, cobranças |
| 👩‍🏫 Professor | `professor` | `professor123` | Turmas da Prof.ª Ana Ribeiro e alunos matriculados (`carlos`, `beatriz` também) |
| 🎓 Aluno | `aluno` | `aluno123` | João: 2 obrigatórias — espaço para testar matrícula e cancelamento |
| 🎓 Aluno | `maria` | `aluno123` | Grade completa (4 + 2): limite atingido |
| 🎓 Aluno | `lucas` | `aluno123` | Aluno de Ciência da Computação |

O cenário inclui: **ES102 lotada (60/60)**, disciplinas **abaixo do mínimo** (ES106, ES107, SI302), o semestre anterior **encerrado** (com disciplina ativa e cancelada e cobranças emitidas) e o próximo semestre **em preparação**. Os alunos `aluno01`…`aluno60` (senha `aluno123`) completam as turmas.

---

## 🚀 Deploy

### Render + MongoDB Atlas (publicado)

O arquivo [`render.yaml`](render.yaml) é um *Blueprint* do Render que publica os dois serviços a partir deste repositório:

| Serviço | Tipo no Render | URL |
| :-- | :-- | :-- |
| Front-end (React + Vite) | Site estático (CDN) | <https://matriz-lab3.onrender.com> |
| API (Spring Boot) | Web service Docker (`backend/Dockerfile`) | <https://matriz-lab3-api.onrender.com> |

1. No Atlas, em **Network Access**, libere `0.0.0.0/0` (o plano gratuito do Render não tem IP de saída fixo).
2. No Render: **New → Blueprint**, selecione o repositório e informe o `MONGODB_URI` quando solicitado. O `JWT_SECRET` é gerado automaticamente.
3. A cada push no `main`, o Render publica novamente o serviço cujos arquivos mudaram.

> [!NOTE]
> No plano gratuito a API hiberna após 15 minutos sem uso; o primeiro acesso depois disso leva cerca de 1 minuto. O front-end continua no ar e mostra a mensagem de erro até a API acordar — basta tentar o login novamente.

### Outros provedores

1. **Build:**

```bash
cd frontend && npm run build        # gera frontend/dist
cd ../backend && ./mvnw clean package   # gera backend/target/matriz-api-1.0.0.jar
```

2. **Ambiente:** configure `MONGODB_URI`, `JWT_SECRET` (forte) e `SEED_ENABLED=false` na API; no front, `VITE_API_URL` apontando para a API publicada (e `CORS_ALLOWED_ORIGINS` na API com o domínio do front).

3. **Execução:**

```bash
java -jar backend/target/matriz-api-1.0.0.jar
npx serve -s frontend/dist   # ou Nginx/Vercel/Netlify
```

As imagens Docker (`backend/Dockerfile`, `frontend/Dockerfile`) podem ser publicadas em qualquer provedor de containers (Render, Railway, Fly.io...).

---

## 📂 Estrutura de Pastas

```
.
├── README.md                     # 📘 Documentação principal (histórias de usuário incluídas)
├── LICENSE                       # ⚖️ Licença MIT
├── .github/workflows/ci.yml      # 🤖 CI: testes e build a cada push
├── docker-compose.yml            # 🐳 MongoDB + API + front-end
├── render.yaml                   # 🚀 Blueprint de deploy no Render (API Docker + site estático)
├── .env.example                  # 🧩 Variáveis do docker-compose (Atlas)
│
├── docs/
│   ├── enunciado-lab03.pdf       # 📄 Enunciado da atividade
│   ├── MODELAGEM.md              # 🔁 Histórico v1→v2 e alinhamento modelo↔código↔testes
│   ├── images/                   # 🖼️ Logo e capturas de tela
│   └── uml/
│       ├── v1/                   # 🧩 Casos de uso, classes, pacotes (análise inicial)
│       └── v2/                   # 🧩 Versão corrigida + componentes + sequências
│
├── backend/                      # ☕ Spring Boot 4 · Java 25 · Maven
│   ├── Dockerfile
│   ├── .env.example
│   ├── pom.xml
│   └── src/
│       ├── main/java/br/com/matriz/
│       │   ├── config/           # 🔧 SecurityConfig (JWT/CORS), EncerramentoAgendado
│       │   ├── controller/       # 🎮 Endpoints REST /api/**
│       │   ├── dto/              # ✉️ Records de requisição/resposta
│       │   ├── exception/        # 💥 Exceções de domínio e handler global
│       │   ├── integracao/       # 🔌 Porta SistemaCobrancas + adaptador local
│       │   ├── model/            # 🧬 Domínio (documentos MongoDB com regras)
│       │   ├── repository/       # 🗄️ Spring Data MongoDB
│       │   ├── security/         # 🛡️ TokenService, @UsuarioLogado
│       │   ├── seed/             # 🌱 Dados de demonstração
│       │   └── service/          # ⚙️ Casos de uso
│       ├── main/resources/application.properties
│       └── test/java/br/com/matriz/
│           ├── model/            # 🧪 Testes unitários do domínio
│           └── api/              # 🧪 Integração (MockMvc + Testcontainers)
│
└── frontend/                     # ⚛️ React 19 + Vite 7
    ├── Dockerfile · nginx.conf
    ├── .env.example
    ├── public/matriz.svg
    ├── test/                     # 🧪 node:test
    └── src/
        ├── api/                  # 🔌 Cliente HTTP com JWT
        ├── auth/                 # 🔐 AuthContext
        ├── components/           # 🧱 UI (Badge, Meter, Modal, Toast), Layout, useApi
        ├── pages/
        │   ├── Login.jsx
        │   ├── aluno/            # 🎓 Matrícula, histórico & cobranças
        │   ├── professor/        # 👩‍🏫 Turmas
        │   └── secretaria/       # 🏛️ Visão geral, currículos, cursos, disciplinas, pessoas, cobranças
        ├── styles/               # 🎨 Design tokens e estilos globais
        └── utils/                # 🛠️ Formatação
```

---

## 🎥 Demonstração

### 🌐 Aplicação Web

| Tela | Captura de Tela |
| :---: | :---: |
| **Login** | **Aluno — matrícula (grade 4 + 2, vagas e cobrança)** |
| <img src="docs/images/login.png" alt="Login" width="420"> | <img src="docs/images/aluno-matricula.png" alt="Painel de matrícula do aluno" width="420"> |
| **Aluno — grade completa (limite atingido)** | **Aluno — histórico & cobranças** |
| <img src="docs/images/aluno-grade-completa.png" alt="Grade completa" width="420"> | <img src="docs/images/aluno-historico.png" alt="Histórico do aluno" width="420"> |
| **Professor — turmas e alunos** | **Secretaria — visão geral** |
| <img src="docs/images/professor-turmas.png" alt="Turmas do professor" width="420"> | <img src="docs/images/secretaria-visao.png" alt="Visão geral" width="420"> |
| **Secretaria — currículo do semestre** | **Secretaria — encerrar período** |
| <img src="docs/images/secretaria-curriculos.png" alt="Currículos" width="420"> | <img src="docs/images/secretaria-encerrar.png" alt="Encerrar período" width="420"> |
| **Secretaria — cursos e suas disciplinas** | **Secretaria — disciplinas** |
| <img src="docs/images/secretaria-cursos.png" alt="Cursos" width="420"> | <img src="docs/images/secretaria-disciplinas.png" alt="Disciplinas" width="420"> |
| **Secretaria — pessoas** | **Secretaria — novo cadastro** |
| <img src="docs/images/secretaria-usuarios.png" alt="Pessoas" width="420"> | <img src="docs/images/secretaria-novo-usuario.png" alt="Novo usuário" width="420"> |
| **Secretaria — cobranças notificadas** | |
| <img src="docs/images/secretaria-cobrancas.png" alt="Cobranças" width="420"> | |

### 📱 Versão Mobile

A interface é responsiva: no celular a grade vira 2 colunas e o menu passa para uma faixa rolável.

| Aluno — matrícula no celular |
| :---: |
| <img src="docs/images/mobile-aluno.png" alt="Versão mobile do painel do aluno" height="500"> |

### 💻 Exemplo de Saída no Terminal (API)

#### 1. Login

```bash
curl -s -X POST http://localhost:8080/api/auth/login \
     -H 'Content-Type: application/json' \
     -d '{"login":"aluno","senha":"aluno123"}'
```

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "expiraEm": "2026-11-30T06:25:18Z",
  "usuario": { "id": "6b0c...", "nome": "João Pedro Santos", "login": "aluno", "perfil": "ALUNO", "matricula": "2026001" }
}
```

#### 2. Tentativa de matrícula em disciplina lotada

```bash
curl -s -X POST http://localhost:8080/api/aluno/matriculas \
     -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
     -d '{"ofertaId":"<id da ES102>","tipo":"OBRIGATORIA"}'
```

```json
{ "mensagem": "Inscrições encerradas: a disciplina atingiu 60 alunos.", "campos": {} }
```

#### 3. Log do sistema de cobranças e do encerramento

```text
INFO  SistemaCobrancasLocal : [cobranças] aluno=6b0ca629... semestre=2027/1 itens=3 total=1670.00 status=PREVIA
INFO  SistemaCobrancasLocal : [cobranças] aluno=6b0ca629... semestre=2027/1 itens=2 total=1330.00 status=PREVIA
INFO  CurriculoService      : Semestre 2026/2 encerrado: 2 ofertas ativas, 1 canceladas, 9 alunos notificados
```

---

## 🧪 Testes

### Back-end — 21 testes unitários e de integração (27 no total com o front)

```bash
cd backend
./mvnw test
```

| Suíte | Tipo | O que cobre |
| :-- | :-- | :-- |
| `OfertaTest` | unitário | Lotação em 60, reabertura ao cancelar, ativação com ≥ 3, cancelamento com < 3 |
| `AlunoTest` | unitário | Limite 4 + 2, matrícula duplicada, autenticação com BCrypt |
| `CurriculoTest` | unitário | Período/ciclo de vida do currículo, recálculo da cobrança |
| `AutenticacaoIntegrationTest` | integração | 401 sem login, senha errada, 403 entre perfis, validação de campos, política de CORS |
| `MatriculaFluxoIntegrationTest` | integração | Fluxo completo do semestre, **8 inscrições simultâneas na última vaga** (apenas 1 entra), regras da secretaria |

*Ferramentas: JUnit 5, Spring MockMvc e **Testcontainers** (sobe um MongoDB 8 real — requer Docker).*

### Front-end

```bash
cd frontend
npm test
```
*Ferramenta: `node:test` (formatação de moeda/datas, ocupação de vagas, rótulos).*

### Integração contínua

O workflow [`ci.yml`](.github/workflows/ci.yml) roda `./mvnw test` (JDK 25) e `npm test` + `npm run build` (Node 22) a cada push e pull request.

---

## 🔗 Documentações utilizadas

* 📖 [Spring Boot](https://docs.spring.io/spring-boot/index.html)
* 📖 [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
* 📖 [Spring Security — OAuth2 Resource Server (JWT)](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
* 📖 [MongoDB Atlas](https://www.mongodb.com/docs/atlas/)
* 📖 [React](https://react.dev/reference/react) · [React Router](https://reactrouter.com/) · [Vite](https://vite.dev/config/)
* 📖 [Testcontainers — MongoDB](https://java.testcontainers.org/modules/databases/mongodb/)
* 📖 [PlantUML](https://plantuml.com/)
* 📖 [Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/)

---

## 👥 Autores

| 👤 Nome | :octocat: GitHub |
|---------|-----------------|
| Álvaro Barbosa | <a href="https://github.com/barskosa"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="40px" height="40px" alt="GitHub"></a> [@barskosa](https://github.com/barskosa) |

---

## 🤝 Contribuição

1. Faça um `fork` do projeto.
2. Crie uma branch (`git checkout -b feature/minha-feature`).
3. Faça commits seguindo **[Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/)** (`feat:`, `fix:`, `docs:`, `test:`...).
4. Rode `./mvnw test` e `npm test`, atualize a documentação e, se mudar o modelo, crie uma **nova versão** em `docs/uml` (preservando as anteriores).
5. Abra um **Pull Request**.

---

## 🙏 Agradecimentos

* [**Engenharia de Software PUC Minas**](https://www.instagram.com/engsoftwarepucminas/) — pelo apoio institucional e estrutura acadêmica.
* [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) — pelos ensinamentos em **Desenvolvimento e Integração de Aplicações Web** e pelo template deste README.

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](LICENSE)**.

---
