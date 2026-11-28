package com.bolsotranquilo.app.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.bolsotranquilo.app.model.Conta;
import com.bolsotranquilo.app.model.Correntista;
import com.bolsotranquilo.app.model.enums.Papel;
import com.bolsotranquilo.app.service.CategoriaService;
import com.bolsotranquilo.app.service.ComentarioService;
import com.bolsotranquilo.app.service.ContaService;
import com.bolsotranquilo.app.service.TransacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TransacaoControllerTest {

    @Test
    void defaultsTheStatementToTheCurrentMonth() {
        TransacaoService transacaoService = mock(TransacaoService.class);
        ContaService contaService = mock(ContaService.class);
        Conta conta = conta(12L, 34L);
        when(contaService.buscarPorId(12L)).thenReturn(conta);
        when(transacaoService.listarPorContaEPeriodo(
                org.mockito.ArgumentMatchers.eq(12L),
                org.mockito.ArgumentMatchers.any(LocalDate.class),
                org.mockito.ArgumentMatchers.any(LocalDate.class)))
                .thenReturn(List.of());
        when(transacaoService.calcularSaldo(List.of())).thenReturn(BigDecimal.ZERO);
        TransacaoController controller = new TransacaoController(
                transacaoService, contaService, mock(CategoriaService.class), mock(ComentarioService.class));
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("correntistaId", 34L);
        session.setAttribute("papel", Papel.CORRENTISTA);
        LocalDate hoje = LocalDate.now();

        String view = controller.listar(12L, null, null, new ExtendedModelMap(), session);

        assertEquals("transacao/lista", view);
        verify(transacaoService).listarPorContaEPeriodo(
                12L, hoje.withDayOfMonth(1), hoje.withDayOfMonth(hoje.lengthOfMonth()));
    }

    @Test
    void rejectsAnInvalidDateRange() {
        ContaService contaService = mock(ContaService.class);
        when(contaService.buscarPorId(12L)).thenReturn(conta(12L, 34L));
        TransacaoController controller = new TransacaoController(
                mock(TransacaoService.class), contaService,
                mock(CategoriaService.class), mock(ComentarioService.class));
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("correntistaId", 34L);
        session.setAttribute("papel", Papel.CORRENTISTA);

        assertThrows(IllegalArgumentException.class,
                () -> controller.listar(12L, LocalDate.of(2026, 2, 1),
                        LocalDate.of(2026, 1, 1), new ExtendedModelMap(), session));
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
