package com.bolsotranquilo.app.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.bolsotranquilo.app.model.Categoria;
import com.bolsotranquilo.app.repository.CategoriaRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<Categoria> listarAtivas() {
        return categoriaRepository.findByAtivaTrueOrderByNaturezaAscOrdemAsc();
    }

    public List<Categoria> listarTodas() {
        return categoriaRepository.findAllByOrderByNaturezaAscOrdemAsc();
    }

    public Page<Categoria> listarTodas(Pageable pageable) {
        return categoriaRepository.findAll(pageable);
    }

    public Categoria salvar(Categoria categoria) {
        return categoriaRepository.save(categoria);
    }

    public Categoria atualizar(Long id, Categoria dados) {
        Categoria categoria = buscarPorId(id);
        categoria.setNome(dados.getNome());
        categoria.setNatureza(dados.getNatureza());
        categoria.setOrdem(dados.getOrdem());
        categoria.setAtiva(dados.isAtiva());
        return categoriaRepository.save(categoria);
    }

    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Categoria não encontrada: " + id));
    }
}
