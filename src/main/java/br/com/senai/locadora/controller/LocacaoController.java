package br.com.senai.locadora.controller;

import br.com.senai.locadora.dto.LocacaoRequestDTO;
import br.com.senai.locadora.dto.LocacaoResponseDTO;
import br.com.senai.locadora.entity.StatusLocacao;
import br.com.senai.locadora.service.LocacaoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/*
 * ============================================================================
 *  LocacaoController - /locacoes   (na base: SolicitacaoController)
 * ============================================================================
 *   POST  /locacoes                                    -> 201 + Location
 *   GET   /locacoes[?veiculoId=&status=&cpfCliente=]   -> 200
 *   GET   /locacoes/{id}                               -> 200 / 404
 *   PUT   /locacoes/{id}                               -> 200
 *   PATCH /locacoes/{id}/finalizacao                   -> 200
 *   PATCH /locacoes/{id}/cancelamento                  -> 200
 *
 *  Controller NÃO tem regra: recebe, valida o formato (@Valid), chama o
 *  service e devolve o status HTTP. Mudança de status = PATCH (altera só
 *  uma parte do recurso; nada é apagado).
 * ============================================================================
 */
@RestController
@RequestMapping("/locacoes")
public class LocacaoController {

    private final LocacaoService locacaoService;

    public LocacaoController(LocacaoService locacaoService) {
        this.locacaoService = locacaoService;
    }

    @PostMapping
    public ResponseEntity<LocacaoResponseDTO> registrar(@Valid @RequestBody LocacaoRequestDTO dto) {
        LocacaoResponseDTO criada = locacaoService.registrar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @GetMapping
    public ResponseEntity<List<LocacaoResponseDTO>> listar(
            @RequestParam(required = false) Long veiculoId,
            @RequestParam(required = false) StatusLocacao status,
            @RequestParam(required = false) String cpfCliente) {
        return ResponseEntity.ok(locacaoService.listar(veiculoId, status, cpfCliente));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LocacaoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(locacaoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LocacaoResponseDTO> atualizar(@PathVariable Long id,
                                                        @Valid @RequestBody LocacaoRequestDTO dto) {
        return ResponseEntity.ok(locacaoService.atualizar(id, dto));
    }

    @PatchMapping("/{id}/finalizacao")
    public ResponseEntity<LocacaoResponseDTO> finalizar(@PathVariable Long id) {
        return ResponseEntity.ok(locacaoService.finalizar(id));
    }

    @PatchMapping("/{id}/cancelamento")
    public ResponseEntity<LocacaoResponseDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(locacaoService.cancelar(id));
    }
}
