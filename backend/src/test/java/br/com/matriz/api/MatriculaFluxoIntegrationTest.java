package br.com.matriz.api;

import br.com.matriz.dto.MatriculaDtos.MatriculaRequest;
import br.com.matriz.exception.RegraNegocioException;
import br.com.matriz.model.*;
import br.com.matriz.repository.CobrancaRepository;
import br.com.matriz.repository.OfertaRepository;
import br.com.matriz.service.MatriculaService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Fluxo completo: secretaria monta o semestre, alunos se matriculam, professor consulta, período encerra. */
class MatriculaFluxoIntegrationTest extends BaseIntegracao {

    @Autowired OfertaRepository ofertas;
    @Autowired CobrancaRepository cobrancas;
    @Autowired MatriculaService matriculaService;

    private String curso;
    private String professorId;

    private String disciplina(String codigo, String valor) throws Exception {
        return idDe(postJson("/api/disciplinas", tokenSecretaria, """
                {"codigo":"%s","nome":"Disciplina %s","creditos":4,"valor":%s,"cursoId":"%s"}
                """.formatted(codigo, codigo, valor, curso)).andExpect(status().isCreated()));
    }

    private String aluno(String login) throws Exception {
        return idDe(postJson("/api/usuarios", tokenSecretaria, """
                {"perfil":"ALUNO","nome":"Aluno %s","login":"%s","senha":"aluno123","matricula":"%s","cursoId":"%s"}
                """.formatted(login, login, login, curso)).andExpect(status().isCreated()));
    }

    private String semestreAberto(List<String> disciplinas, List<String> ofertasCriadas) throws Exception {
        LocalDate hoje = LocalDate.now();
        String cur = idDe(postJson("/api/curriculos", tokenSecretaria, """
                {"semestre":"2027/1","inicio":"%s","fim":"%s"}""".formatted(hoje.minusDays(1), hoje.plusDays(10)))
                .andExpect(status().isCreated()));
        for (String d : disciplinas) {
            ofertasCriadas.add(idDe(postJson("/api/curriculos/" + cur + "/ofertas", tokenSecretaria,
                    "{\"disciplinaId\":\"%s\",\"professorId\":\"%s\"}".formatted(d, professorId))
                    .andExpect(status().isCreated())));
        }
        postJson("/api/curriculos/" + cur + "/abrir", tokenSecretaria, "")
                .andExpect(status().isOk()).andExpect(jsonPath("$.aceitaMatriculas").value(true));
        return cur;
    }

    private void prepararCatalogo() throws Exception {
        curso = idDe(postJson("/api/cursos", tokenSecretaria, "{\"nome\":\"Engenharia de Software\",\"creditos\":240}"));
        professorId = idDe(postJson("/api/usuarios", tokenSecretaria,
                "{\"perfil\":\"PROFESSOR\",\"nome\":\"Paula\",\"login\":\"paula\",\"senha\":\"prof123\"}"));
    }

    private String matricular(String token, String oferta, String tipo) throws Exception {
        return postJson("/api/aluno/matriculas", token,
                "{\"ofertaId\":\"%s\",\"tipo\":\"%s\"}".formatted(oferta, tipo))
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    void fluxoCompletoDoSemestre() throws Exception {
        prepararCatalogo();
        List<String> discs = new ArrayList<>();
        for (int i = 1; i <= 7; i++) discs.add(disciplina("D0" + i, "500.00"));
        List<String> o = new ArrayList<>();
        String cur = semestreAberto(discs, o);

        List<String> tokens = new ArrayList<>();
        for (String login : List.of("aluno1", "aluno2", "aluno3")) { aluno(login); tokens.add(login(login, "aluno123")); }
        String t1 = tokens.getFirst();

        // HU08/HU09: 4 obrigatórias + 2 optativas; a 5ª obrigatória e a 3ª optativa são recusadas
        for (int i = 0; i < 4; i++)
            postJson("/api/aluno/matriculas", t1, "{\"ofertaId\":\"%s\",\"tipo\":\"OBRIGATORIA\"}".formatted(o.get(i)))
                    .andExpect(status().isCreated());
        postJson("/api/aluno/matriculas", t1, "{\"ofertaId\":\"%s\",\"tipo\":\"OBRIGATORIA\"}".formatted(o.get(4)))
                .andExpect(status().is(422));
        for (int i = 4; i < 6; i++)
            postJson("/api/aluno/matriculas", t1, "{\"ofertaId\":\"%s\",\"tipo\":\"OPTATIVA\"}".formatted(o.get(i)))
                    .andExpect(status().isCreated());
        postJson("/api/aluno/matriculas", t1, "{\"ofertaId\":\"%s\",\"tipo\":\"OPTATIVA\"}".formatted(o.get(6)))
                .andExpect(status().is(422));
        // duplicada
        postJson("/api/aluno/matriculas", t1, "{\"ofertaId\":\"%s\",\"tipo\":\"OPTATIVA\"}".formatted(o.getFirst()))
                .andExpect(status().is(422));

        // HU13/HU14: cobrança prévia com 6 itens
        get("/api/aluno/painel", t1).andExpect(status().isOk())
                .andExpect(jsonPath("$.obrigatorias.usadas").value(4))
                .andExpect(jsonPath("$.optativas.usadas").value(2))
                .andExpect(jsonPath("$.cobranca.itens", hasSize(6)))
                .andExpect(jsonPath("$.cobranca.valorTotal").value(3000.0))
                .andExpect(jsonPath("$.cobranca.status").value("PREVIA"));

        // HU10: cancelamento libera a grade e atualiza a cobrança
        String painel = get("/api/aluno/painel", t1).andReturn().getResponse().getContentAsString();
        List<String> optativas = JsonPath.read(painel, "$.matriculas[?(@.tipo=='OPTATIVA')].id");
        String matriculaOptativa = optativas.getFirst();
        delete("/api/aluno/matriculas/" + matriculaOptativa, t1).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADA"));
        get("/api/aluno/painel", t1).andExpect(jsonPath("$.optativas.usadas").value(1))
                .andExpect(jsonPath("$.cobranca.valorTotal").value(2500.0));
        // outro aluno não pode cancelar matrícula alheia
        delete("/api/aluno/matriculas/" + matriculaOptativa, tokens.get(1)).andExpect(status().isNotFound());

        // a oferta 0 recebe os 3 alunos; a oferta 1 só tem o aluno 1
        matricular(tokens.get(1), o.getFirst(), "OBRIGATORIA");
        matricular(tokens.get(2), o.getFirst(), "OBRIGATORIA");

        // HU15: professor vê os alunos da disciplina
        String prof = login("paula", "prof123");
        get("/api/professor/ofertas/" + o.getFirst() + "/alunos", prof)
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(3)));

        // HU12: encerramento ativa a oferta com 3 alunos e cancela as demais
        postJson("/api/curriculos/" + cur + "/encerrar", tokenSecretaria, "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ofertasAtivas").value(1))
                .andExpect(jsonPath("$.ofertasCanceladas").value(6))
                .andExpect(jsonPath("$.alunosNotificados").value(3));
        assertEquals(StatusOferta.ATIVA, ofertas.findById(o.getFirst()).orElseThrow().getStatus());
        assertEquals(StatusOferta.CANCELADA, ofertas.findById(o.get(1)).orElseThrow().getStatus());

        // cobrança emitida apenas com a disciplina que vai ocorrer
        get("/api/aluno/painel", t1)
                .andExpect(jsonPath("$.cobranca.status").value("EMITIDA"))
                .andExpect(jsonPath("$.cobranca.itens", hasSize(1)))
                .andExpect(jsonPath("$.matriculas[?(@.status=='DISCIPLINA_CANCELADA')]", hasSize(4)));

        // HU06: fora do período não há matrícula
        postJson("/api/aluno/matriculas", t1, "{\"ofertaId\":\"%s\",\"tipo\":\"OBRIGATORIA\"}".formatted(o.get(6)))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.mensagem").value(org.hamcrest.Matchers.containsString("Fora do período")));
    }

    @Test
    void inscricoesSimultaneasNaoUltrapassam60Alunos() throws Exception {
        prepararCatalogo();
        List<String> o = new ArrayList<>();
        semestreAberto(List.of(disciplina("CONC", "100.00")), o);
        Oferta oferta = ofertas.findById(o.getFirst()).orElseThrow();
        oferta.setInscritos(Oferta.MAXIMO_ALUNOS - 1); // última vaga
        ofertas.save(oferta);

        List<String> alunos = new ArrayList<>();
        for (int i = 0; i < 8; i++) alunos.add(aluno("conc" + i));

        AtomicInteger sucessos = new AtomicInteger();
        AtomicInteger recusas = new AtomicInteger();
        CountDownLatch largada = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(alunos.size())) {
            List<Future<?>> futuros = new ArrayList<>();
            for (String alunoId : alunos) {
                futuros.add(pool.submit(() -> {
                    largada.await();
                    try {
                        matriculaService.matricular(alunoId, new MatriculaRequest(o.getFirst(), TipoMatricula.OBRIGATORIA));
                        sucessos.incrementAndGet();
                    } catch (RegraNegocioException e) {
                        recusas.incrementAndGet();
                    }
                    return null;
                }));
            }
            largada.countDown();
            for (Future<?> f : futuros) f.get(30, TimeUnit.SECONDS);
        }
        assertEquals(1, sucessos.get());
        assertEquals(alunos.size() - 1, recusas.get());
        Oferta depois = ofertas.findById(o.getFirst()).orElseThrow();
        assertEquals(60, depois.getInscritos());
        assertEquals(StatusOferta.LOTADA, depois.getStatus());
    }

    @Test
    void secretariaNaoAbreSemestreSemOfertasNemDuplicaDisciplina() throws Exception {
        prepararCatalogo();
        String d = disciplina("X1", "10.00");
        LocalDate hoje = LocalDate.now();
        String cur = idDe(postJson("/api/curriculos", tokenSecretaria, """
                {"semestre":"2027/2","inicio":"%s","fim":"%s"}""".formatted(hoje, hoje.plusDays(5))));
        postJson("/api/curriculos/" + cur + "/abrir", tokenSecretaria, "").andExpect(status().is(422));
        String oferta = "{\"disciplinaId\":\"%s\",\"professorId\":\"%s\"}".formatted(d, professorId);
        postJson("/api/curriculos/" + cur + "/ofertas", tokenSecretaria, oferta).andExpect(status().isCreated());
        postJson("/api/curriculos/" + cur + "/ofertas", tokenSecretaria, oferta).andExpect(status().is(422));
        postJson("/api/curriculos", tokenSecretaria, """
                {"semestre":"2027/2","inicio":"%s","fim":"%s"}""".formatted(hoje, hoje)).andExpect(status().is(422));
        postJson("/api/curriculos", tokenSecretaria, """
                {"semestre":"2028-1","inicio":"%s","fim":"%s"}""".formatted(hoje, hoje)).andExpect(status().isBadRequest());
    }
}
