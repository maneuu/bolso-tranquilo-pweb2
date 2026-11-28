package com.bolsotranquilo.app.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.bolsotranquilo.app.model.Categoria;
import com.bolsotranquilo.app.model.Transacao;
import com.bolsotranquilo.app.repository.TransacaoRepository;
import com.bolsotranquilo.app.web.dto.OrcamentoCategoriaDto;
import org.springframework.stereotype.Service;

@Service
public class OrcamentoService {

    private final TransacaoRepository transacaoRepository;
    private final CategoriaService categoriaService;

    public OrcamentoService(TransacaoRepository transacaoRepository, CategoriaService categoriaService) {
        this.transacaoRepository = transacaoRepository;
        this.categoriaService = categoriaService;
    }

    public RelatorioAnual gerar(Long contaId, int ano) {
        List<Categoria> categoriasCadastradas = categoriaService.listarTodas();
        Map<Long, BigDecimal[]> valoresPorCategoria = new LinkedHashMap<>();
        for (Categoria categoria : categoriasCadastradas) {
            BigDecimal[] valores = new BigDecimal[12];
            java.util.Arrays.fill(valores, BigDecimal.ZERO);
            valoresPorCategoria.put(categoria.getId(), valores);
        }

        LocalDate inicio = LocalDate.of(ano, 1, 1);
        LocalDate fim = LocalDate.of(ano, 12, 31);
        List<Transacao> transacoes = transacaoRepository
                .findByContaIdAndDataBetweenOrderByDataDesc(contaId, inicio, fim);
        for (Transacao transacao : transacoes) {
            BigDecimal[] valores = valoresPorCategoria.get(transacao.getCategoria().getId());
            if (valores != null) {
                int mes = transacao.getData().getMonthValue() - 1;
                valores[mes] = valores[mes].add(transacao.getValor());
            }
        }

        List<OrcamentoCategoriaDto> categorias = new ArrayList<>();
        BigDecimal[] totaisMensaisArray = new BigDecimal[12];
        java.util.Arrays.fill(totaisMensaisArray, BigDecimal.ZERO);
        BigDecimal totalAnual = BigDecimal.ZERO;

        for (Categoria categoria : categoriasCadastradas) {
            BigDecimal[] valores = valoresPorCategoria.get(categoria.getId());
            List<BigDecimal> valoresMensais = List.of(valores);
            BigDecimal totalCategoria = valoresMensais.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            for (int mes = 0; mes < valores.length; mes++) {
                totaisMensaisArray[mes] = totaisMensaisArray[mes].add(valores[mes]);
            }
            totalAnual = totalAnual.add(totalCategoria);
            categorias.add(new OrcamentoCategoriaDto(
                    categoria.getId(), categoria.getNome(), categoria.getNatureza(),
                    valoresMensais, totalCategoria));
        }

        return new RelatorioAnual(ano, categorias, List.of(totaisMensaisArray), totalAnual);
    }

    public record RelatorioAnual(
            int ano,
            List<OrcamentoCategoriaDto> categorias,
            List<BigDecimal> totaisMensais,
            BigDecimal totalAnual) {
    }
}
