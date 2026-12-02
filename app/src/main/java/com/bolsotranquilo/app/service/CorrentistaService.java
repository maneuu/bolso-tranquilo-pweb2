package com.bolsotranquilo.app.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bolsotranquilo.app.model.Correntista;
import com.bolsotranquilo.app.model.enums.Papel;
import com.bolsotranquilo.app.repository.CorrentistaRepository;

@Service
public class CorrentistaService {

    private final CorrentistaRepository correntistaRepository;
    private final PasswordEncoder passwordEncoder;

    public CorrentistaService(CorrentistaRepository correntistaRepository, PasswordEncoder passwordEncoder) {
        this.correntistaRepository = correntistaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Correntista cadastrar(Correntista correntista) {
        correntistaRepository.findByLoginIgnoreCase(correntista.getLogin()).ifPresent(existente -> {
            throw new IllegalArgumentException("Já existe um correntista com esse login.");
        });
        correntista.setSenha(passwordEncoder.encode(correntista.getSenha()));
        return correntistaRepository.save(correntista);
    }

    public Correntista buscarPorLogin(String login) {
        return correntistaRepository.findByLoginIgnoreCase(login)
                .orElseThrow(() -> new NoSuchElementException("Correntista não encontrado: " + login));
    }

    public List<Correntista> listarTodos() {
        return correntistaRepository.findAll();
    }

    public Page<Correntista> listarTodos(Pageable pageable) {
        return correntistaRepository.findAll(pageable);
    }

    public Correntista buscarPorId(Long id) {
        return correntistaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Correntista não encontrado: " + id));
    }

    public void alterarBloqueio(Long id, boolean bloqueado) {
        Correntista correntista = buscarPorId(id);
        if (correntista.getPapel() != Papel.CORRENTISTA) {
            throw new IllegalArgumentException("Somente correntistas podem ser bloqueados.");
        }
        correntista.setBloqueado(bloqueado);
        correntistaRepository.save(correntista);
    }

    public void excluir(Long id) {
        correntistaRepository.delete(buscarPorId(id));
    }
}
