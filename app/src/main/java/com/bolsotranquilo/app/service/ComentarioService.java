package com.bolsotranquilo.app.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.bolsotranquilo.app.model.Comentario;
import com.bolsotranquilo.app.model.Transacao;
import com.bolsotranquilo.app.repository.ComentarioRepository;

@Service
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final TransacaoService transacaoService;

    public ComentarioService(ComentarioRepository comentarioRepository, TransacaoService transacaoService) {
        this.comentarioRepository = comentarioRepository;
        this.transacaoService = transacaoService;
    }

    public Comentario adicionar(Long transacaoId, String texto) {
        validarTexto(texto);
        Transacao transacao = transacaoService.buscarPorId(transacaoId);

        Comentario comentario = new Comentario();
        comentario.setTransacao(transacao);
        comentario.setTexto(texto);
        return comentarioRepository.save(comentario);
    }

    public Comentario editar(Long comentarioId, String novoTexto) {
        validarTexto(novoTexto);
        Comentario comentario = buscarPorId(comentarioId);
        comentario.setTexto(novoTexto);
        return comentarioRepository.save(comentario);
    }

    public void excluir(Long comentarioId) {
        comentarioRepository.deleteById(comentarioId);
    }

    public Comentario buscarPorId(Long id) {
        return comentarioRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Comentário não encontrado: " + id));
    }

    public List<Comentario> buscarPorTransacao(Long transacaoId) {
        return comentarioRepository.findByTransacaoId(transacaoId);
    }

    // Valida o parâmetro textual antes de chegar ao banco.
    private void validarTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Digite um comentário.");
        }
        if (texto.length() > 500) {
            throw new IllegalArgumentException("O comentário deve ter no máximo 500 caracteres.");
        }
    }
}
