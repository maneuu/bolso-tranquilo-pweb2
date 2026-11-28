package com.bolsotranquilo.app.security;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.bolsotranquilo.app.model.Correntista;
import com.bolsotranquilo.app.service.CorrentistaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final CorrentistaService correntistaService;

    public LoginInterceptor(CorrentistaService correntistaService) {
        this.correntistaService = correntistaService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        var session = request.getSession(false);
        if (session != null && session.getAttribute("correntistaId") instanceof Long correntistaId) {
            try {
                Correntista correntista = correntistaService.buscarPorId(correntistaId);
                if (!correntista.isBloqueado()) {
                    return true;
                }
            } catch (java.util.NoSuchElementException exception) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
                return false;
            }
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login");
        return false;
    }
}
