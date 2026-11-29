package br.com.matriz.controller;

import br.com.matriz.dto.CobrancaDtos.CobrancaResponse;
import br.com.matriz.service.CobrancaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Cobranças recebidas pelo sistema de cobranças — consulta da secretaria (ROLE_SECRETARIA). */
@RestController
@RequestMapping("/api/cobrancas")
public class CobrancaController {

    private final CobrancaService service;

    public CobrancaController(CobrancaService service) {
        this.service = service;
    }

    @GetMapping
    public List<CobrancaResponse> listar() {
        return service.todas();
    }
}
