package br.com.senai.locadora.dto;

import br.com.senai.locadora.entity.Veiculo;

/*
 * ============================================================================
 *  VeiculoResumoDTO   (na base: ItemResumoDTO)
 * ============================================================================
 *  Versão curta do veículo que aparece DENTRO da locação:
 *    "veiculo": { "id": 1, "placa": "BRA2E19", "modelo": "Polo" }
 *  Troque os campos para ficar IGUAL ao exemplo do enunciado.
 * ============================================================================
 */
public record VeiculoResumoDTO(
        Long id,
        String placa,
        String modelo
) {
    public static VeiculoResumoDTO fromEntity(Veiculo v) {
        return new VeiculoResumoDTO(v.getId(), v.getPlaca(), v.getModelo());
    }
}
