package br.com.senai.locadora.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/*
 * ============================================================================
 *  LocacaoRequestDTO - corpo do POST /locacoes e PUT /locacoes/{id}
 *  (na base: SolicitacaoRequestDTO)
 * ============================================================================
 *  - O veículo chega pelo ID (veiculoId), nunca o objeto inteiro.
 *  - Só tem o que o CLIENTE informa. NÃO tem status, diárias nem valores:
 *    tudo isso é calculado pelo service.
 *  - LocalDate: o JSON manda "2027-03-10". Data inválida ("2027-02-30")
 *    -> 400 automático.
 *  - "\\d{11}" -> exatamente 11 dígitos (CPF sem pontos e traço).
 *  - Regras que COMPARAM campos (fim >= início) ou dependem de HOJE ficam
 *    no SERVICE, não aqui.
 * ============================================================================
 */
public record LocacaoRequestDTO(

        @NotBlank(message = "O nome do cliente é obrigatório")
        @Size(max = 150, message = "O nome do cliente deve ter no máximo 150 caracteres")
        String cliente,

        @NotBlank(message = "O CPF do cliente é obrigatório")
        @Pattern(regexp = "\\d{11}", message = "O CPF deve ter 11 dígitos numéricos")
        String cpfCliente,

        @NotNull(message = "A data de início é obrigatória")
        LocalDate dataInicio,

        @NotNull(message = "A data de término é obrigatória")
        LocalDate dataFim,

        @NotNull(message = "O veículo é obrigatório")
        Long veiculoId
) {
}
