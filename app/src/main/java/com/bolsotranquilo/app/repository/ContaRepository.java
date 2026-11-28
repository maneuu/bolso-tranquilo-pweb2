package com.bolsotranquilo.app.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.bolsotranquilo.app.model.Conta;

public interface ContaRepository extends JpaRepository<Conta, Long> {

    List<Conta> findByCorrentistaId(Long correntistaId);

    Page<Conta> findByCorrentistaId(Long correntistaId, Pageable pageable);
}
