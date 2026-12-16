package br.com.espacobelezajk.backend.service;

import br.com.espacobelezajk.backend.dto.ServicoResponse;
import br.com.espacobelezajk.backend.repository.ServicoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServicoService {

    private final ServicoRepository servicoRepository;

    public ServicoService(ServicoRepository servicoRepository) {
        this.servicoRepository = servicoRepository;
    }

    public List<ServicoResponse> listarAtivos() {
        return servicoRepository.findByAtivoTrueOrderByNomeAsc().stream()
                .map(ServicoResponse::de)
                .toList();
    }
}