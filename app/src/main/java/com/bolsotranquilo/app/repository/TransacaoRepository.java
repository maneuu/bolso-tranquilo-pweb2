package com.bolsotranquilo.app.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.bolsotranquilo.app.model.enums.Movimento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bolsotranquilo.app.model.Transacao;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    List<Transacao> findByContaIdOrderByDataDesc(Long contaId);

    List<Transacao> findByContaIdAndDataGreaterThanEqualOrderByDataDesc(Long contaId, LocalDate dataInicio);

    List<Transacao> findByContaIdAndDataLessThanEqualOrderByDataDesc(Long contaId, LocalDate dataFim);

    List<Transacao> findByContaIdAndDataBetweenOrderByDataDesc(Long contaId,
                                                                LocalDate dataInicio,
                                                                LocalDate dataFim);

    Page<Transacao> findByContaId(Long contaId, Pageable pageable);

    Page<Transacao> findByContaIdAndDataGreaterThanEqual(Long contaId, LocalDate dataInicio, Pageable pageable);

    Page<Transacao> findByContaIdAndDataLessThanEqual(Long contaId, LocalDate dataFim, Pageable pageable);

    Page<Transacao> findByContaIdAndDataBetween(Long contaId,
                                                 LocalDate dataInicio,
                                                 LocalDate dataFim,
                                                 Pageable pageable);

    String SALDO_POR_CONTA = """
            select coalesce(sum(case when t.movimento = :credito then t.valor else -t.valor end), 0)
            from Transacao t
            where t.conta.id = :contaId
            """;

    @Query(SALDO_POR_CONTA)
    BigDecimal calcularSaldoPorConta(@Param("contaId") Long contaId,
                                     @Param("credito") Movimento credito);

    @Query(SALDO_POR_CONTA + " and t.data >= :dataInicio")
    BigDecimal calcularSaldoDesde(@Param("contaId") Long contaId,
                                  @Param("dataInicio") LocalDate dataInicio,
                                  @Param("credito") Movimento credito);

    @Query(SALDO_POR_CONTA + " and t.data <= :dataFim")
    BigDecimal calcularSaldoAte(@Param("contaId") Long contaId,
                                @Param("dataFim") LocalDate dataFim,
                                @Param("credito") Movimento credito);

    @Query(SALDO_POR_CONTA + " and t.data between :dataInicio and :dataFim")
    BigDecimal calcularSaldoEntre(@Param("contaId") Long contaId,
                                  @Param("dataInicio") LocalDate dataInicio,
                                  @Param("dataFim") LocalDate dataFim,
                                  @Param("credito") Movimento credito);
}
