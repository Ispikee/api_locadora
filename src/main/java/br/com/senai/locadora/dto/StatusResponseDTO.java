package br.com.senai.locadora.dto;

/*
 * ============================================================================
 *  [FIXO] StatusResponseDTO - resposta da rota pública GET /status
 * ============================================================================
 *  Gera exatamente:  { "status": "online" }
 *  Copie igual.
 * ============================================================================
 */
public record StatusResponseDTO(String status) {
}
