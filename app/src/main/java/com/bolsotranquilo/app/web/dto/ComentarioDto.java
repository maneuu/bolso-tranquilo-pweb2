package com.bolsotranquilo.app.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ComentarioDto {

    // O texto é validado na entrada, antes de chamar o serviço.
    @NotBlank(message = "Digite um comentário.")
    @Size(max = 500, message = "O comentário deve ter no máximo 500 caracteres.")
    private String texto;
}
