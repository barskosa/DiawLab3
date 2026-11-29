package br.com.matriz.model;

import br.com.matriz.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OfertaTest {

    private Oferta comInscritos(int n) {
        Oferta o = new Oferta("cur", "disc", "prof");
        for (int i = 0; i < n; i++) o.registrarInscricao();
        return o;
    }

    @Test
    void encerraInscricoesAoAtingir60Alunos() {
        Oferta o = comInscritos(59);
        assertEquals(StatusOferta.ABERTA, o.getStatus());
        o.registrarInscricao();
        assertEquals(60, o.getInscritos());
        assertEquals(StatusOferta.LOTADA, o.getStatus());
        assertFalse(o.possuiVagas());
        var e = assertThrows(RegraNegocioException.class, o::registrarInscricao);
        assertTrue(e.getMessage().contains("60"));
    }

    @Test
    void cancelamentoReabreOfertaLotada() {
        Oferta o = comInscritos(60);
        o.liberarVaga();
        assertEquals(59, o.getInscritos());
        assertEquals(StatusOferta.ABERTA, o.getStatus());
        assertTrue(o.possuiVagas());
    }

    @Test
    void consolidaComoAtivaComPeloMenos3Alunos() {
        Oferta o = comInscritos(3);
        o.consolidar();
        assertEquals(StatusOferta.ATIVA, o.getStatus());
    }

    @Test
    void consolidaComoCanceladaComMenosDe3Alunos() {
        Oferta o = comInscritos(2);
        o.consolidar();
        assertEquals(StatusOferta.CANCELADA, o.getStatus());
        assertThrows(RegraNegocioException.class, o::registrarInscricao);
    }

    @Test
    void ofertaLotadaTambemFicaAtivaNoEncerramento() {
        Oferta o = comInscritos(60);
        o.consolidar();
        assertEquals(StatusOferta.ATIVA, o.getStatus());
    }
}
