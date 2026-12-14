package br.com.senai.locadora.dto;

import br.com.senai.locadora.entity.Locacao;
import br.com.senai.locadora.entity.StatusLocacao;

import java.math.BigDecimal;
import java.time.LocalDate;

/*
 * ============================================================================
 *  LocacaoResponseDTO   (na base: SolicitacaoResponseDTO)
 * ============================================================================
 *  O veículo aparece RESUMIDO (VeiculoResumoDTO), como no enunciado.
 * ============================================================================
 */
public record LocacaoResponseDTO(
        Long id,
        String cliente,
        String cpfCliente,
        LocalDate dataInicio,
        LocalDate dataFim,
        Integer quantidadeDiarias,
        BigDecimal valorDiaria,
        BigDecimal valorTotal,
        StatusLocacao status,
        VeiculoResumoDTO veiculo
) {
    public static LocacaoResponseDTO fromEntity(Locacao l) {
        return new LocacaoResponseDTO(
                l.getId(),
                l.getCliente(),
                l.getCpfCliente(),
                l.getDataInicio(),
                l.getDataFim(),
                l.getQuantidadeDiarias(),
                l.getValorDiaria(),
                l.getValorTotal(),
                l.getStatus(),
                VeiculoResumoDTO.fromEntity(l.getVeiculo())
        );
    }
}
