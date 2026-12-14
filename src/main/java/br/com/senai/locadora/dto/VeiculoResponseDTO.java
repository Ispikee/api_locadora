package br.com.senai.locadora.dto;

import br.com.senai.locadora.entity.Categoria;
import br.com.senai.locadora.entity.Veiculo;

import java.math.BigDecimal;

/*
 * ============================================================================
 *  VeiculoResponseDTO   (na base: ItemResponseDTO)
 * ============================================================================
 *  O que a API DEVOLVE. Nunca devolva a entidade direto: ela tem a lista
 *  de locações (LAZY), o que causaria erro ou JSON gigante/infinito.
 * ============================================================================
 */
public record VeiculoResponseDTO(
        Long id,
        String placa,
        String marca,
        String modelo,
        Integer ano,
        Categoria categoria,
        BigDecimal valorDiaria,
        Boolean ativo
) {
    public static VeiculoResponseDTO fromEntity(Veiculo v) {
        return new VeiculoResponseDTO(
                v.getId(),
                v.getPlaca(),
                v.getMarca(),
                v.getModelo(),
                v.getAno(),
                v.getCategoria(),
                v.getValorDiaria(),
                v.getAtivo()
        );
    }
}
