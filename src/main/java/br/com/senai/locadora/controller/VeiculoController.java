package br.com.senai.locadora.controller;

import br.com.senai.locadora.dto.VeiculoRequestDTO;
import br.com.senai.locadora.dto.VeiculoResponseDTO;
import br.com.senai.locadora.entity.Categoria;
import br.com.senai.locadora.service.VeiculoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

/*
 * ============================================================================
 *  VeiculoController - /veiculos   (na base: ItemController)
 * ============================================================================
 *   POST /veiculos                                         -> 201 + Location
 *   GET  /veiculos[?categoria=]                            -> 200
 *   GET  /veiculos/disponiveis?dataInicio=...&dataFim=...  -> 200 / 400 / 422
 *   GET  /veiculos/{id}                                    -> 200 / 404
 *   PUT  /veiculos/{id}                                    -> 200 / 404
 *
 *  NOVIDADE: @RequestParam OBRIGATÓRIO (sem required=false).
 *    Se faltar, o Spring lança MissingServletRequestParameterException e o
 *    GlobalExceptionHandler responde 400.
 *  @DateTimeFormat(iso = DATE) ensina o Spring a ler "2027-03-10" da URL.
 *  (No corpo JSON isso não é preciso; o Jackson já entende.)
 * ============================================================================
 */
@RestController
@RequestMapping("/veiculos")
public class VeiculoController {

    private final VeiculoService veiculoService;

    public VeiculoController(VeiculoService veiculoService) {
        this.veiculoService = veiculoService;
    }

    @PostMapping
    public ResponseEntity<VeiculoResponseDTO> cadastrar(@Valid @RequestBody VeiculoRequestDTO dto) {
        VeiculoResponseDTO criado = veiculoService.cadastrar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping
    public ResponseEntity<List<VeiculoResponseDTO>> listar(@RequestParam(required = false) Categoria categoria) {
        return ResponseEntity.ok(veiculoService.listar(categoria));
    }

    /* Rota fixa "/disponiveis" convive com "/{id}": o Spring prefere a fixa. */
    @GetMapping("/disponiveis")
    public ResponseEntity<List<VeiculoResponseDTO>> listarDisponiveis(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return ResponseEntity.ok(veiculoService.listarDisponiveis(dataInicio, dataFim));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VeiculoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(veiculoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VeiculoResponseDTO> atualizar(@PathVariable Long id,
                                                        @Valid @RequestBody VeiculoRequestDTO dto) {
        return ResponseEntity.ok(veiculoService.atualizar(id, dto));
    }
}
