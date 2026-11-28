package com.bolsotranquilo.app.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.bolsotranquilo.app.model.Correntista;
import com.bolsotranquilo.app.model.enums.Papel;
import com.bolsotranquilo.app.repository.CorrentistaRepository;

@Service
public class CorrentistaService {

    private final CorrentistaRepository correntistaRepository;

    public CorrentistaService(CorrentistaRepository correntistaRepository) {
        this.correntistaRepository = correntistaRepository;
    }

    public Correntista cadastrar(Correntista correntista) {
        correntistaRepository.findByLoginIgnoreCase(correntista.getLogin()).ifPresent(existente -> {
            throw new IllegalArgumentException("Já existe um correntista com esse login.");
        });
        return correntistaRepository.save(correntista);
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
