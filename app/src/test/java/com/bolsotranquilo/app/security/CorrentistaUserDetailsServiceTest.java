package com.bolsotranquilo.app.security;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.bolsotranquilo.app.model.Correntista;
import com.bolsotranquilo.app.model.enums.Papel;
import com.bolsotranquilo.app.repository.CorrentistaRepository;
import com.bolsotranquilo.app.service.CorrentistaService;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CorrentistaUserDetailsServiceTest {

    @Test
    void loadsLegacyPasswordAndRejectsBlockedAccount() {
        CorrentistaRepository repository = mock(CorrentistaRepository.class);
        Correntista correntista = new Correntista();
        correntista.setLogin("ana");
        correntista.setSenha("senha-legada");
        correntista.setPapel(Papel.CORRENTISTA);
        correntista.setBloqueado(true);
        when(repository.findByLoginIgnoreCase("ana")).thenReturn(Optional.of(correntista));

        var user = new CorrentistaUserDetailsService(repository).loadUserByUsername("ana");

        assertEquals("{noop}senha-legada", user.getPassword());
        assertTrue(user.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_CORRENTISTA")));
        assertFalse(user.isEnabled());
    }

    @Test
    void storesNewPasswordsEncoded() {
        CorrentistaRepository repository = mock(CorrentistaRepository.class);
        PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        when(repository.findByLoginIgnoreCase("ana")).thenReturn(Optional.empty());
        when(repository.save(org.mockito.ArgumentMatchers.any(Correntista.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        Correntista correntista = new Correntista();
        correntista.setLogin("ana");
        correntista.setSenha("senha-nova");
        correntista.setPapel(Papel.CORRENTISTA);

        Correntista saved = new CorrentistaService(repository, passwordEncoder).cadastrar(correntista);

        assertTrue(passwordEncoder.matches("senha-nova", saved.getSenha()));
        assertFalse(saved.getSenha().equals("senha-nova"));
    }
}
