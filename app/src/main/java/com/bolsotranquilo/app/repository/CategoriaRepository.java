package com.bolsotranquilo.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bolsotranquilo.app.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findByAtivaTrueOrderByNaturezaAscOrdemAsc();

    List<Categoria> findAllByOrderByNaturezaAscOrdemAsc();
}
