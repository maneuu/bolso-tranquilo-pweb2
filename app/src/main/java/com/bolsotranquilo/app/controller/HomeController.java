package com.bolsotranquilo.app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.security.core.Authentication;
import com.bolsotranquilo.app.security.UsuarioAutenticado;

@Controller
public class HomeController {

    private final UsuarioAutenticado usuarioAutenticado;

    public HomeController(UsuarioAutenticado usuarioAutenticado) {
        this.usuarioAutenticado = usuarioAutenticado;
    }

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (!usuarioAutenticado.isAdministrador(authentication)) {
            return "inicio-correntista";
        }
        return "index";
    }
}