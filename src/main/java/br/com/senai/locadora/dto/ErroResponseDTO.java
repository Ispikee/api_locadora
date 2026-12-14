package br.com.senai.locadora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/*
 * ============================================================================
 *  [FIXO] ErroResponseDTO - formato das respostas de ERRO
 * ============================================================================
 *  Copie igual. Exemplo de resposta:
 *    {
 *      "timestamp": "2027-03-10T10:15:30",
 *      "status": 404,
 *      "erro": "Not Found",
 *      "mensagem": "Item não encontrado com o id 99",
 *      "path": "/itens/99"
 *    }
 *  Em erro de validação aparece também:
 *    "campos": { "nome": "O nome é obrigatório" }
 *
 *  @JsonInclude(NON_NULL): "campos" só aparece quando não for null.
 *
 *  SE FALTAR TEMPO NA PROVA: os enunciados costumam dizer que "não é
 *  necessário um formato avançado de erro". Daria para devolver só a
 *  mensagem (String). Mas este arquivo é pequeno e vale a pena copiar.
 * ============================================================================
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResponseDTO(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String path,
        Map<String, String> campos
) {
}
