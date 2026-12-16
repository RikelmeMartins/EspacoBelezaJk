package br.com.espacobelezajk.backend.service;

import br.com.espacobelezajk.backend.dto.SalvarServicoRequest;
import br.com.espacobelezajk.backend.dto.ServicoResponse;
import br.com.espacobelezajk.backend.entity.Servico;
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

    public List<ServicoResponse> listarTodos() {
        return servicoRepository.findAllByOrderByNomeAsc().stream()
                .map(ServicoResponse::de)
                .toList();
    }

    public ServicoResponse criar(SalvarServicoRequest req) {
        Servico servico = new Servico(req.nome().trim(), req.duracaoMin(), req.preco());
        return ServicoResponse.de(servicoRepository.save(servico));
    }
}