package br.com.senai.locadora.dto;

import br.com.senai.locadora.entity.Categoria;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/*
 * ============================================================================
 *  VeiculoRequestDTO - corpo do POST /veiculos e PUT /veiculos/{id}
 *  (na base: ItemRequestDTO)
 * ============================================================================
 *  NOVIDADES:
 *   - @Pattern com REGEX de placa:
 *       [A-Z]{3}   -> 3 letras maiúsculas
 *       \\d        -> 1 dígito  (em Java a barra é escrita DUAS vezes)
 *       [A-Z0-9]   -> letra (Mercosul) OU dígito (padrão antigo)
 *       \\d{2}     -> 2 dígitos
 *     Aceita "ABC1234" e "BRA2E19".
 *   - Enum no DTO (Categoria): basta @NotNull. Se vier texto que não existe
 *     no enum, o próprio Jackson recusa (400).
 *   - @Min(1990) -> limite fixo vai na anotação. O limite que DEPENDE DA DATA
 *     ATUAL (ano <= ano atual + 1) vai no SERVICE, porque anotação só aceita
 *     constante.
 * ============================================================================
 */
public record VeiculoRequestDTO(

        @NotBlank(message = "A placa é obrigatória")
        @Pattern(regexp = "[A-Z]{3}\\d[A-Z0-9]\\d{2}",
                message = "A placa deve estar no formato ABC1234 ou ABC1D23")
        String placa,

        @NotBlank(message = "A marca é obrigatória")
        @Size(max = 60, message = "A marca deve ter no máximo 60 caracteres")
        String marca,

        @NotBlank(message = "O modelo é obrigatório")
        @Size(max = 80, message = "O modelo deve ter no máximo 80 caracteres")
        String modelo,

        @NotNull(message = "O ano é obrigatório")
        @Min(value = 1990, message = "O ano deve ser maior ou igual a 1990")
        Integer ano,

        @NotNull(message = "A categoria é obrigatória")
        Categoria categoria,

        @NotNull(message = "O valor da diária é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor da diária deve ser de no mínimo 0.01")
        @Digits(integer = 8, fraction = 2, message = "O valor da diária deve ter no máximo 2 casas decimais")
        BigDecimal valorDiaria,

        /* opcional: se não vier, o service assume true */
        Boolean ativo
) {
}
