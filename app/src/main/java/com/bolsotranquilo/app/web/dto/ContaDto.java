package com.bolsotranquilo.app.web.dto;

import com.bolsotranquilo.app.model.enums.TipoConta;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ContaDto {

    // Mantém a regra do formulário fora da entidade JPA.
    @NotBlank(message = "Informe o número da conta.")
    @Size(max = 30, message = "O número deve ter no máximo 30 caracteres.")
    private String numero;

    @NotBlank(message = "Informe a descrição.")
    @Size(max = 100, message = "A descrição deve ter no máximo 100 caracteres.")
    private String descricao;

    @NotNull(message = "Selecione o tipo da conta.")
    private TipoConta tipo;

    @Min(value = 1, message = "O dia deve ser entre 1 e 31.")
    @Max(value = 31, message = "O dia deve ser entre 1 e 31.")
    private Integer diaFechamento;

    @AssertTrue(message = "Informe o dia de fechamento para contas cartão.")
    public boolean isDiaFechamentoValido() {
        return tipo != TipoConta.CARTAO || diaFechamento != null;
    }
}
