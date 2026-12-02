package com.bolsotranquilo.app.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.bolsotranquilo.app.repository.CorrentistaRepository;

@Service
public class CorrentistaUserDetailsService implements UserDetailsService {

    private final CorrentistaRepository correntistaRepository;

    public CorrentistaUserDetailsService(CorrentistaRepository correntistaRepository) {
        this.correntistaRepository = correntistaRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String login) {
        var correntista = correntistaRepository.findByLoginIgnoreCase(login.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Login ou senha inválidos."));
        String senha = correntista.getSenha();
        senha = senha != null && !senha.startsWith("{") ? "{noop}" + senha : senha;
        return User.withUsername(correntista.getLogin())
                .password(senha)
                .roles(correntista.getPapel().name())
                .disabled(correntista.isBloqueado())
                .build();
    }
}
