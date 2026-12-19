package com.example.helpdesk.controller;

import com.example.helpdesk.dto.ChamadoRequest;
import com.example.helpdesk.dto.ChamadoResponse;
import com.example.helpdesk.dto.ChamadoUpdateRequest;
import com.example.helpdesk.dto.PaginaResponse;
import com.example.helpdesk.model.StatusChamado;
import com.example.helpdesk.service.ChamadoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints REST de {@code /chamados}. Entrada e saída usam DTOs: a entidade
 * JPA nunca é exposta nem preenchida direto pelo JSON do cliente.
 */
@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoService chamadoService;

    public ChamadoController(ChamadoService chamadoService) {
        this.chamadoService = chamadoService;
    }

    @GetMapping
    public ResponseEntity<PaginaResponse<ChamadoResponse>> listar(
            @RequestParam(required = false) StatusChamado status,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho) {
        return ResponseEntity.ok(PaginaResponse.de(
                chamadoService.listar(status, pagina, tamanho), ChamadoResponse::from));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChamadoResponse> buscarPorId(@PathVariable Long id) {
        return chamadoService.buscarPorId(id)
                .map(ChamadoResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ChamadoResponse> criar(@Valid @RequestBody ChamadoRequest request) {
        ChamadoResponse criado = ChamadoResponse.from(chamadoService.criar(request.paraEntidade()));
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChamadoResponse> atualizar(@PathVariable Long id,
                                                     @Valid @RequestBody ChamadoUpdateRequest request) {
        return ResponseEntity.ok(ChamadoResponse.from(chamadoService.atualizar(id, request.paraEntidade())));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ChamadoResponse> atualizarStatus(@PathVariable Long id, @RequestParam StatusChamado status) {
        return ResponseEntity.ok(ChamadoResponse.from(chamadoService.atualizarStatus(id, status)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        chamadoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
