package com.bolsotranquilo.app.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.bolsotranquilo.app.model.Categoria;
import com.bolsotranquilo.app.model.Transacao;
import com.bolsotranquilo.app.model.enums.NaturezaCategoria;
import com.bolsotranquilo.app.repository.TransacaoRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrcamentoServiceTest {

    @Test
    void sumsEachCategoryByMonthAndBuildsAnnualTotals() {
        Categoria salario = categoria(1L, "Salário", NaturezaCategoria.ENTRADA);
        Categoria moradia = categoria(2L, "Moradia", NaturezaCategoria.SAIDA);
        CategoriaService categoriaService = mock(CategoriaService.class);
        TransacaoRepository transacaoRepository = mock(TransacaoRepository.class);
        when(categoriaService.listarTodas()).thenReturn(List.of(salario, moradia));
        when(transacaoRepository.findByContaIdAndDataBetweenOrderByDataDesc(
                7L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)))
                .thenReturn(List.of(
                        transacao(salario, LocalDate.of(2026, 1, 5), "1000.00"),
                        transacao(salario, LocalDate.of(2026, 1, 20), "250.00"),
                        transacao(moradia, LocalDate.of(2026, 2, 1), "400.00")));

        var relatorio = new OrcamentoService(transacaoRepository, categoriaService).gerar(7L, 2026);

        assertEquals(2, relatorio.categorias().size());
        assertMoney("1250.00", relatorio.categorias().get(0).getValoresMensais().get(0));
        assertMoney("1250.00", relatorio.categorias().get(0).getTotal());
        assertMoney("400.00", relatorio.categorias().get(1).getValoresMensais().get(1));
        assertMoney("0", relatorio.categorias().get(1).getValoresMensais().get(0));
        assertMoney("1250.00", relatorio.totaisMensais().get(0));
        assertMoney("400.00", relatorio.totaisMensais().get(1));
        assertMoney("1650.00", relatorio.totalAnual());
        verify(transacaoRepository).findByContaIdAndDataBetweenOrderByDataDesc(
                7L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
    }

    private Categoria categoria(Long id, String nome, NaturezaCategoria natureza) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNome(nome);
        categoria.setNatureza(natureza);
        return categoria;
    }

    private Transacao transacao(Categoria categoria, LocalDate data, String valor) {
        Transacao transacao = new Transacao();
        transacao.setCategoria(categoria);
        transacao.setData(data);
        transacao.setValor(new BigDecimal(valor));
        return transacao;
    }

    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
