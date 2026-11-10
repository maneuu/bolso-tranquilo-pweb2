package com.bolsotranquilo.app.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.bolsotranquilo.app.model.enums.Movimento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TransacaoDto {

    // A validação acontece antes de converter o DTO em entidade.
    @NotNull(message = "Informe a data.")
    private LocalDate data;

    @NotBlank(message = "Informe a descrição.")
    @Size(max = 150, message = "A descrição deve ter no máximo 150 caracteres.")
    private String descricao;

    @NotNull(message = "Informe o valor.")
    @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero.")
    private BigDecimal valor;

    @NotNull(message = "Selecione o movimento.")
    private Movimento movimento;

    @NotNull(message = "Selecione a categoria.")
    private Long categoriaId;

    private Long id;
}
