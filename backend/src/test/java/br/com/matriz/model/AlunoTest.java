package br.com.matriz.model;

import br.com.matriz.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AlunoTest {

    private final Aluno aluno = new Aluno("Ana", "ana", null, "1", "curso");

    private static Matricula matricula(String ofertaId, TipoMatricula tipo) {
        Oferta o = new Oferta("cur", "disc-" + ofertaId, "prof");
        o.setId(ofertaId);
        return new Matricula("aluno", o, tipo, Instant.now());
    }

    @Test
    void permiteAte4ObrigatoriasE2Optativas() {
        List<Matricula> ativas = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            aluno.validarNovaMatricula("o" + i, TipoMatricula.OBRIGATORIA, ativas);
            ativas.add(matricula("o" + i, TipoMatricula.OBRIGATORIA));
        }
        assertThrows(RegraNegocioException.class,
                () -> aluno.validarNovaMatricula("o9", TipoMatricula.OBRIGATORIA, ativas));
        for (int i = 4; i < 6; i++) {
            aluno.validarNovaMatricula("o" + i, TipoMatricula.OPTATIVA, ativas);
            ativas.add(matricula("o" + i, TipoMatricula.OPTATIVA));
        }
        var e = assertThrows(RegraNegocioException.class,
                () -> aluno.validarNovaMatricula("o9", TipoMatricula.OPTATIVA, ativas));
        assertTrue(e.getMessage().contains("2"));
    }

    @Test
    void impedeMatriculaDuplicadaNaMesmaOferta() {
        var ativas = List.of(matricula("o1", TipoMatricula.OBRIGATORIA));
        assertThrows(RegraNegocioException.class,
                () -> aluno.validarNovaMatricula("o1", TipoMatricula.OPTATIVA, ativas));
    }

    @Test
    void autenticaSomenteComASenhaCorreta() {
        var encoder = new BCryptPasswordEncoder(4);
        aluno.definirSenha("segredo1", encoder);
        assertNotEquals("segredo1", aluno.getSenhaHash());
        assertTrue(aluno.autenticar("segredo1", encoder));
        assertFalse(aluno.autenticar("outra", encoder));
        assertFalse(aluno.autenticar(null, encoder));
    }
}
