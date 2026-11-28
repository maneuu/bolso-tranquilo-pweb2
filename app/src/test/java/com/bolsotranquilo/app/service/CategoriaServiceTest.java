package com.bolsotranquilo.app.service;

import java.util.Optional;

import com.bolsotranquilo.app.model.Categoria;
import com.bolsotranquilo.app.model.enums.NaturezaCategoria;
import com.bolsotranquilo.app.repository.CategoriaRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CategoriaServiceTest {

    @Test
    void updatesAnExistingCategoryWithoutReplacingItsIdentity() {
        CategoriaRepository repository = mock(CategoriaRepository.class);
        Categoria existente = new Categoria();
        existente.setId(8L);
        existente.setNome("Nome antigo");
        existente.setNatureza(NaturezaCategoria.SAIDA);
        existente.setOrdem(2);
        when(repository.findById(8L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);
        Categoria dados = new Categoria();
        dados.setNome("Nome atualizado");
        dados.setNatureza(NaturezaCategoria.INVESTIMENTO);
        dados.setOrdem(4);
        dados.setAtiva(false);

        Categoria atualizada = new CategoriaService(repository).atualizar(8L, dados);

        assertEquals(8L, atualizada.getId());
        assertEquals("Nome atualizado", atualizada.getNome());
        assertEquals(NaturezaCategoria.INVESTIMENTO, atualizada.getNatureza());
        assertEquals(4, atualizada.getOrdem());
        assertEquals(false, atualizada.isAtiva());
        verify(repository).save(existente);
    }
}
