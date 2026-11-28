package com.bolsotranquilo.app.web.dto;

import java.math.BigDecimal;
import java.util.List;

import com.bolsotranquilo.app.model.enums.NaturezaCategoria;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class OrcamentoCategoriaDto {

    private Long id;
    private String nome;
    private NaturezaCategoria natureza;
    private List<BigDecimal> valoresMensais;
    private BigDecimal total;
}
