package com.bolsotranquilo.app.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.bolsotranquilo.app.model.Correntista;
import com.bolsotranquilo.app.service.CorrentistaService;

@Component
public class UsuarioAutenticado {

    private final CorrentistaService correntistaService;

    public UsuarioAutenticado(CorrentistaService correntistaService) {
        this.correntistaService = correntistaService;
    }

    public boolean isAdministrador(Authentication authentication) {
        return authentication != null
                && authentication.getAuthorities().stream()
                        .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMINISTRADOR"));
    }

    public Long getId(Authentication authentication) {
        return getCorrentista(authentication).getId();
    }

    public String getNome(Authentication authentication) {
        return getCorrentista(authentication).getNome();
    }

    private Correntista getCorrentista(Authentication authentication) {
        return correntistaService.buscarPorLogin(authentication.getName());
    }
}
