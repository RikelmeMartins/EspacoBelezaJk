package br.com.espacobelezajk.backend.repository;

import br.com.espacobelezajk.backend.entity.Agendamento;
import br.com.espacobelezajk.backend.entity.StatusAgendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    Optional<Agendamento> findByToken(UUID token);

    @Query("""
            SELECT a FROM Agendamento a
            WHERE a.status <> br.com.espacobelezajk.backend.entity.StatusAgendamento.CANCELADO
              AND a.inicio < :fim AND a.fim > :inicio
            ORDER BY a.inicio
            """)
    List<Agendamento> buscarAtivosQueCruzam(@Param("inicio") LocalDateTime inicio,
                                            @Param("fim") LocalDateTime fim);

    boolean existsByClienteTelefoneAndStatusAndInicioAfter(String clienteTelefone,
                                                           StatusAgendamento status,
                                                           LocalDateTime agora);

    @Query("""
            SELECT a FROM Agendamento a JOIN FETCH a.servico
            WHERE a.inicio >= :inicio AND a.inicio < :fim
            ORDER BY a.inicio
            """)

    List<Agendamento> buscarAgendaDoPeriodo(@Param("inicio") LocalDateTime inicio,
                                            @Param("fim") LocalDateTime fim);

}