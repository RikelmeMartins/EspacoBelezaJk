package br.com.espacobelezajk.backend.repository;

import br.com.espacobelezajk.backend.entity.Servico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicoRepository extends JpaRepository<Servico, Long> {

    List<Servico> findByAtivoTrueOrderByNomeAsc();

    List<Servico> findAllByOrderByNomeAsc();
}