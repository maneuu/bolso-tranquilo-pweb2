package com.bolsotranquilo.app.web;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import com.bolsotranquilo.app.security.UsuarioAutenticado;

@ControllerAdvice
public class UsuarioModelAdvice {

    private final UsuarioAutenticado usuarioAutenticado;

    public UsuarioModelAdvice(UsuarioAutenticado usuarioAutenticado) {
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @ModelAttribute("usuarioLogado")
    public boolean logado(Authentication authentication) {
        return isLogado(authentication);
    }

    @ModelAttribute("administrador")
    public boolean admin(Authentication authentication) {
        return usuarioAutenticado.isAdministrador(authentication);
    }

    @ModelAttribute("usuarioNome")
    public String nome(Authentication authentication) {
        return !isLogado(authentication)
                ? null : usuarioAutenticado.getNome(authentication);
    }

    @ModelAttribute("usuarioId")
    public Long correntistaId(Authentication authentication) {
        return !isLogado(authentication)
                ? null : usuarioAutenticado.getId(authentication);
    }

    private boolean isLogado(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}
