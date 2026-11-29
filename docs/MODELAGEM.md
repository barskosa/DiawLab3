# Modelagem — histórico de versões e alinhamento com o código

Este documento registra a evolução dos modelos UML do **Matriz** e mostra onde cada elemento
modelado está implementado. Todas as versões ficam preservadas em [`docs/uml`](uml).

| Versão | Pasta | Momento | Diagramas |
| :-: | :-- | :-- | :-- |
| **v1** | [`uml/v1`](uml/v1) | Modelo de análise e projeto estrutural inicial | Casos de uso, classes, pacotes |
| **v2** | [`uml/v2`](uml/v2) | Correção após implementação e feedback em aula | Casos de uso, classes do domínio, classes por camada, pacotes, componentes, 3 sequências |

## O que mudou da v1 para a v2 (e por quê)

| # | Elemento | v1 | v2 | Motivo |
| :-: | :-- | :-- | :-- | :-- |
| 1 | **Oferta** | Vagas, inscritos e status ficavam na própria `Disciplina` | Nova classe `Oferta` (disciplina + semestre + professor + vagas) | A mesma disciplina é oferecida em vários semestres; vagas e ativação pertencem a cada oferta, não ao catálogo |
| 2 | **Status da oferta** | `ativa: boolean` | `StatusOferta` = ABERTA, LOTADA, ATIVA, CANCELADA | Um booleano não representa "inscrições encerradas por lotação" (60) nem "cancelada por falta de alunos" (< 3) |
| 3 | **Concorrência** | — | `Oferta.versao` com `@Version` + `AtualizadorOferta` | Duas inscrições simultâneas na última vaga não podem ultrapassar 60 alunos |
| 4 | **Período de matrículas** | Datas soltas em `Curriculo` e `periodoAberto()` | Value object `PeriodoMatricula` + `StatusCurriculo` (EM_PREPARACAO → MATRICULAS_ABERTAS → MATRICULAS_ENCERRADAS) | Separar "datas" de "ciclo de vida" e permitir encerramento manual ou automático |
| 5 | **Status da matrícula** | Apenas `cancelar()` | `StatusMatricula` = ATIVA, CANCELADA, DISCIPLINA_CANCELADA | Diferenciar o cancelamento feito pelo aluno do cancelamento da disciplina no fim do período |
| 6 | **Limites 4 + 2** | Multiplicidade `0..6` sem regra explícita | `Aluno.MAX_OBRIGATORIAS`, `Aluno.MAX_OPTATIVAS` e `validarNovaMatricula()` | Regra do enunciado passa a ser verificável no domínio e em testes |
| 7 | **Matricular / cancelar** | Métodos em `Aluno` | Orquestrados por `MatriculaService`; `Aluno` só valida | O caso de uso envolve currículo, oferta, matrícula e cobranças — responsabilidade da camada de serviço |
| 8 | **Senha** | `senha: String` | `senhaHash` + `autenticar(senha, encoder)` / `definirSenha()` com BCrypt | Nunca armazenar senha em texto puro |
| 9 | **Sistema de cobranças** | Classe concreta `SistemaCobrancas` | Porta `SistemaCobrancas` (interface) + adaptador `SistemaCobrancasLocal` + `Cobranca`/`ItemCobranca` | O sistema de cobranças é externo; a interface permite trocar a integração sem tocar nas regras |
| 10 | **Persistência** | Diagrama sem referência ao banco | Estereótipos `<<Document>>` e associações por id | Modelo reflete o MongoDB (documentos referenciados por id) |
| 11 | **Casos de uso** | 10 casos, sem encerramento | 15 casos: ofertar disciplina, abrir/encerrar período, ativar/cancelar, consultar cobranças, ator **Agendador** | O encerramento "no final do período" virou caso de uso próprio, inclusive automático |
| 12 | **Arquitetura** | 4 pacotes genéricos | Pacotes reais (`controller`, `service`, `model`, `repository`, `integracao`, `security`, `config`, `dto`, `exception`, `seed`) + diagrama de componentes | Alinhar a documentação à estrutura do repositório |

## Alinhamento modelo ↔ código (v2)

| Classe no diagrama | Arquivo |
| :-- | :-- |
| `Usuario`, `Aluno`, `Professor`, `Secretaria`, `Perfil` | [`model/Usuario.java`](../backend/src/main/java/br/com/matriz/model/Usuario.java), [`Aluno.java`](../backend/src/main/java/br/com/matriz/model/Aluno.java), [`Professor.java`](../backend/src/main/java/br/com/matriz/model/Professor.java), [`Secretaria.java`](../backend/src/main/java/br/com/matriz/model/Secretaria.java) |
| `Curso`, `Disciplina` | [`model/Curso.java`](../backend/src/main/java/br/com/matriz/model/Curso.java), [`model/Disciplina.java`](../backend/src/main/java/br/com/matriz/model/Disciplina.java) |
| `Curriculo`, `PeriodoMatricula`, `StatusCurriculo` | [`model/Curriculo.java`](../backend/src/main/java/br/com/matriz/model/Curriculo.java), [`model/PeriodoMatricula.java`](../backend/src/main/java/br/com/matriz/model/PeriodoMatricula.java) |
| `Oferta`, `StatusOferta` | [`model/Oferta.java`](../backend/src/main/java/br/com/matriz/model/Oferta.java) |
| `Matricula`, `TipoMatricula`, `StatusMatricula` | [`model/Matricula.java`](../backend/src/main/java/br/com/matriz/model/Matricula.java) |
| `Cobranca`, `ItemCobranca`, `StatusCobranca` | [`model/Cobranca.java`](../backend/src/main/java/br/com/matriz/model/Cobranca.java) |
| `SistemaCobrancas`, `SistemaCobrancasLocal`, `NotificacaoInscricao` | [`integracao/`](../backend/src/main/java/br/com/matriz/integracao) |
| Services e controllers (diagrama por camada) | [`service/`](../backend/src/main/java/br/com/matriz/service), [`controller/`](../backend/src/main/java/br/com/matriz/controller) |

## Regras de negócio ↔ implementação ↔ testes

| Regra do enunciado | Onde é garantida | Teste |
| :-- | :-- | :-- |
| Login obrigatório com senha | `SecurityConfig`, `Usuario.autenticar` | `AutenticacaoIntegrationTest`, `AlunoTest.autenticaSomenteComASenhaCorreta` |
| 4 obrigatórias + 2 optativas | `Aluno.validarNovaMatricula` | `AlunoTest`, `MatriculaFluxoIntegrationTest.fluxoCompletoDoSemestre` |
| Matrícula/cancelamento só no período | `Curriculo.validarAceitaMatriculas` | `CurriculoTest`, fluxo completo |
| Máximo de 60 alunos encerra inscrições | `Oferta.registrarInscricao` + `@Version` | `OfertaTest`, `inscricoesSimultaneasNaoUltrapassam60Alunos` |
| Mínimo de 3 alunos para ativar | `Oferta.consolidar`, `CurriculoService.encerrarMatriculas` | `OfertaTest`, fluxo completo |
| Notificar cobranças após inscrição | `CobrancaService.notificar` → `SistemaCobrancas` | `CurriculoTest.cobrancaRecalculaTotalAcadaNotificacao`, fluxo completo |
| Professor vê alunos das suas disciplinas | `TurmaService.alunos` + `Professor.leciona` | fluxo completo |
