package br.com.espacobelezajk.backend.service;

import br.com.espacobelezajk.backend.dto.SalvarServicoRequest;
import br.com.espacobelezajk.backend.dto.ServicoResponse;
import br.com.espacobelezajk.backend.entity.Servico;
import br.com.espacobelezajk.backend.repository.ServicoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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

    @Transactional
    public ServicoResponse editar(Long id, SalvarServicoRequest req) {
        Servico servico = buscar(id);
        servico.setNome(req.nome().trim());
        servico.setDuracaoMin(req.duracaoMin());
        servico.setPreco(req.preco());
        return ServicoResponse.de(servico);
    }

    @Transactional
    public ServicoResponse mudarAtivo(Long id, boolean ativo) {
        Servico servico = buscar(id);
        servico.setAtivo(ativo);
        return ServicoResponse.de(servico);
    }

    private Servico buscar(Long id) {
        return servicoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Serviço não encontrado."));
    }
}