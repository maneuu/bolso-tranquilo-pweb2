package com.bolsotranquilo.app.web.dto;

import com.bolsotranquilo.app.model.enums.Papel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CorrentistaDto {

    // O DTO valida somente os dados recebidos pelo formulário.
    @NotBlank(message = "Informe o nome.")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
    private String nome;

    @NotBlank(message = "Informe o login.")
    @Size(max = 50, message = "O login deve ter no máximo 50 caracteres.")
    private String login;

    @NotBlank(message = "Informe a senha.")
    @Size(min = 6, max = 100, message = "A senha deve ter entre 6 e 100 caracteres.")
    private String senha;

    @NotNull(message = "Selecione o papel.")
    private Papel papel;
}
