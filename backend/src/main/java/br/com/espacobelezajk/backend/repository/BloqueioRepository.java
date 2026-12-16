package br.com.espacobelezajk.backend.repository;

import br.com.espacobelezajk.backend.entity.Bloqueio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BloqueioRepository extends JpaRepository<Bloqueio, Long> {

    @Query("""
            SELECT b FROM Bloqueio b
            WHERE b.inicio < :fim AND b.fim > :inicio
            ORDER BY b.inicio
            """)
    List<Bloqueio> buscarQueCruzam(@Param("inicio") LocalDateTime inicio,
                                   @Param("fim") LocalDateTime fim);

    List<Bloqueio> findByFimAfterOrderByInicioAsc(LocalDateTime momento);
}