package com.bolsotranquilo.app.security;

import com.bolsotranquilo.app.model.Correntista;
import com.bolsotranquilo.app.service.CorrentistaService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoginInterceptorTest {

    @Test
    void invalidatesTheSessionOfABlockedUser() throws Exception {
        CorrentistaService correntistaService = mock(CorrentistaService.class);
        Correntista correntista = new Correntista();
        correntista.setBloqueado(true);
        when(correntistaService.buscarPorId(3L)).thenReturn(correntista);
        LoginInterceptor interceptor = new LoginInterceptor(correntistaService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("correntistaId", 3L);
        request.setSession(session);

        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertTrue(session.isInvalid());
        assertTrue(response.getRedirectedUrl().endsWith("/login"));
    }
}
