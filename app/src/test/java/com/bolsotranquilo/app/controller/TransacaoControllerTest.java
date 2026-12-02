package com.bolsotranquilo.app.controller;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.bolsotranquilo.app.model.Conta;
import com.bolsotranquilo.app.model.Categoria;
import com.bolsotranquilo.app.model.Correntista;
import com.bolsotranquilo.app.model.Transacao;
import com.bolsotranquilo.app.service.CategoriaService;
import com.bolsotranquilo.app.service.ComentarioService;
import com.bolsotranquilo.app.service.ContaService;
import com.bolsotranquilo.app.service.TransacaoService;
import com.bolsotranquilo.app.security.UsuarioAutenticado;
import com.bolsotranquilo.app.web.dto.TransacaoDto;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ExtendedModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TransacaoControllerTest {

    @Test
    void defaultsTheStatementToTheCurrentMonth() {
        TransacaoService transacaoService = mock(TransacaoService.class);
        ContaService contaService = mock(ContaService.class);
        Conta conta = conta(12L, 34L);
        when(contaService.buscarPorId(12L)).thenReturn(conta);
        LocalDate hoje = LocalDate.now();
        LocalDate inicio = hoje.withDayOfMonth(1);
        LocalDate fim = hoje.withDayOfMonth(hoje.lengthOfMonth());
        when(transacaoService.listarPorContaEPeriodo(
                eq(12L), eq(inicio), eq(fim), any(Pageable.class)))
                .thenReturn(Page.empty());
        when(transacaoService.calcularSaldoPorContaEPeriodo(12L, inicio, fim)).thenReturn(BigDecimal.ZERO);
        UsuarioAutenticado usuarioAutenticado = usuarioAutenticado();
        TransacaoController controller = new TransacaoController(
                transacaoService, contaService, mock(CategoriaService.class),
                mock(ComentarioService.class), usuarioAutenticado);

        String view = controller.listar(12L, null, null, 0, 10, new ExtendedModelMap(), authentication());

        assertEquals("transacao/lista", view);
        verify(transacaoService).listarPorContaEPeriodo(eq(12L), eq(inicio), eq(fim), any(Pageable.class));
        verify(transacaoService).calcularSaldoPorContaEPeriodo(12L, inicio, fim);
    }

    @Test
    void rejectsAnInvalidDateRange() {
        ContaService contaService = mock(ContaService.class);
        when(contaService.buscarPorId(12L)).thenReturn(conta(12L, 34L));
        UsuarioAutenticado usuarioAutenticado = usuarioAutenticado();
        TransacaoController controller = new TransacaoController(
                mock(TransacaoService.class), contaService,
                mock(CategoriaService.class), mock(ComentarioService.class), usuarioAutenticado);

        assertThrows(IllegalArgumentException.class,
                () -> controller.listar(12L, LocalDate.of(2026, 2, 1),
                        LocalDate.of(2026, 1, 1), 0, 10, new ExtendedModelMap(), authentication()));
    }

    @Test
    void editFormReceivesThePersistedTransactionDate() {
        TransacaoService transacaoService = mock(TransacaoService.class);
        ContaService contaService = mock(ContaService.class);
        LocalDate data = LocalDate.of(2026, 3, 14);
        Transacao transacao = new Transacao();
        transacao.setId(5L);
        transacao.setData(data);
        transacao.setConta(conta(12L, 34L));
        when(contaService.buscarPorId(12L)).thenReturn(transacao.getConta());
        Categoria categoria = new Categoria();
        categoria.setId(3L);
        transacao.setCategoria(categoria);
        when(transacaoService.buscarPorId(5L)).thenReturn(transacao);
        UsuarioAutenticado usuarioAutenticado = usuarioAutenticado();
        TransacaoController controller = new TransacaoController(
                transacaoService, contaService, mock(CategoriaService.class),
                mock(ComentarioService.class), usuarioAutenticado);
        ExtendedModelMap model = new ExtendedModelMap();

        assertEquals("transacao/form", controller.editar(5L, model, authentication()));
        assertEquals(data, ((TransacaoDto) model.getAttribute("transacao")).getData());
    }

    private UsuarioAutenticado usuarioAutenticado() {
        UsuarioAutenticado usuarioAutenticado = mock(UsuarioAutenticado.class);
        when(usuarioAutenticado.isAdministrador(any(Authentication.class))).thenReturn(false);
        when(usuarioAutenticado.getId(any(Authentication.class))).thenReturn(34L);
        return usuarioAutenticado;
    }

    private Authentication authentication() {
        return mock(Authentication.class);
    }

    private Conta conta(Long contaId, Long correntistaId) {
        Correntista correntista = new Correntista();
        correntista.setId(correntistaId);
        Conta conta = new Conta();
        conta.setId(contaId);
        conta.setCorrentista(correntista);
        return conta;
    }
}
