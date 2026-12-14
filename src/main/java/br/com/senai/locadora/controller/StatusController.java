package br.com.senai.locadora.controller;

import br.com.senai.locadora.dto.StatusResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * ============================================================================
 *  [FIXO] StatusController - GET /status (rota pública)
 * ============================================================================
 *  Copie igual. Responde 200 { "status": "online" } sem pedir login
 *  (liberada com permitAll() no SecurityConfig).
 *
 *  GET porque só consulta, não altera nada no servidor.
 * ============================================================================
 */
@RestController
@RequestMapping("/status")
public class StatusController {

    @GetMapping
    public ResponseEntity<StatusResponseDTO> verificarStatus() {
        return ResponseEntity.ok(new StatusResponseDTO("online"));
    }
}
