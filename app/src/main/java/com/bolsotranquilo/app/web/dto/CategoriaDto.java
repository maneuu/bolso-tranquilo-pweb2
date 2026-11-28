package com.bolsotranquilo.app.web.dto;

import com.bolsotranquilo.app.model.enums.NaturezaCategoria;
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
public class CategoriaDto {

    @NotBlank(message = "Informe o nome da categoria.")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
    private String nome;

    @NotNull(message = "Selecione a natureza da categoria.")
    private NaturezaCategoria natureza;

    @Min(value = 0, message = "A ordem não pode ser negativa.")
    private int ordem;

    private boolean ativa = true;
}
