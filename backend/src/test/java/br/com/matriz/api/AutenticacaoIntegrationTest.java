package br.com.matriz.api;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Login obrigatório e acesso por perfil (HU01). */
class AutenticacaoIntegrationTest extends BaseIntegracao {

    @Test
    void rotasExigemLogin() throws Exception {
        for (String url : new String[]{"/api/cursos", "/api/curriculos", "/api/aluno/painel", "/api/usuarios"}) {
            mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(url))
                    .andExpect(status().isUnauthorized());
        }
        get("/api/cursos", "token-invalido").andExpect(status().isUnauthorized());
    }

    @Test
    void senhaErradaEhRecusadaSemRevelarDetalhes() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"secretaria\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("Usuário ou senha inválidos."));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"naoexiste\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginRetornaTokenEPerfilSemHashDaSenha() throws Exception {
        get("/api/auth/me", tokenSecretaria)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil").value("SECRETARIA"))
                .andExpect(content().string(not(containsString("senha"))));
    }

    @Test
    void cadaPerfilAcessaSomenteSuaArea() throws Exception {
        String curso = idDe(postJson("/api/cursos", tokenSecretaria, "{\"nome\":\"ES\",\"creditos\":200}")
                .andExpect(status().isCreated()));
        postJson("/api/usuarios", tokenSecretaria, """
                {"perfil":"ALUNO","nome":"Ana","login":"ana","senha":"aluno123","matricula":"1","cursoId":"%s"}
                """.formatted(curso)).andExpect(status().isCreated())
                .andExpect(content().string(not(containsString("senhaHash"))));
        postJson("/api/usuarios", tokenSecretaria, """
                {"perfil":"PROFESSOR","nome":"Paulo","login":"paulo","senha":"prof123"}
                """).andExpect(status().isCreated());
        String aluno = login("ana", "aluno123");
        String professor = login("paulo", "prof123");

        get("/api/usuarios", aluno).andExpect(status().isForbidden());
        postJson("/api/cursos", aluno, "{\"nome\":\"X\",\"creditos\":1}").andExpect(status().isForbidden());
        get("/api/professor/ofertas", aluno).andExpect(status().isForbidden());
        get("/api/aluno/painel", professor).andExpect(status().isForbidden());
        get("/api/cobrancas", professor).andExpect(status().isForbidden());
        get("/api/aluno/painel", aluno).andExpect(status().isOk());
        get("/api/professor/ofertas", professor).andExpect(status().isOk());
    }

    @Test
    void corsAceitaFrontConfiguradoEMesmaOrigemERecusaOrigemDesconhecida() throws Exception {
        String corpo = "{\"login\":\"secretaria\",\"senha\":\"secretaria123\"}";
        // front-end publicado em origem configurada (ex.: docker compose na porta 3000)
        mvc.perform(post("/api/auth/login").header("Origin", "http://localhost:3000")
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
        // atrás de proxy que preserva o Host (Vite/Nginx): mesma origem, qualquer porta
        mvc.perform(post("/api/auth/login").header("Origin", "http://localhost:5174").header("Host", "localhost:5174")
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk());
        // site desconhecido
        mvc.perform(post("/api/auth/login").header("Origin", "https://site-malicioso.example")
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isForbidden());
    }

    @Test
    void validaCamposDoCadastro() throws Exception {
        postJson("/api/usuarios", tokenSecretaria, "{\"perfil\":\"ALUNO\",\"nome\":\"\",\"login\":\"a\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.login").exists());
    }
}
