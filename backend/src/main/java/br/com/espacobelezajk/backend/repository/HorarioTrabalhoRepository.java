package br.com.espacobelezajk.backend.repository;

import br.com.espacobelezajk.backend.entity.HorarioTrabalho;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HorarioTrabalhoRepository extends JpaRepository<HorarioTrabalho, Long> {

    List<HorarioTrabalho> findByDiaSemanaOrderByHoraInicioAsc(Short diaSemana);

    List<HorarioTrabalho> findAllByOrderByDiaSemanaAscHoraInicioAsc();

}