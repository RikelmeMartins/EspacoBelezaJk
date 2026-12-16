package br.com.espacobelezajk.backend.service;

import br.com.espacobelezajk.backend.dto.BloqueioResponse;
import br.com.espacobelezajk.backend.dto.CriarBloqueioRequest;
import br.com.espacobelezajk.backend.entity.Bloqueio;
import br.com.espacobelezajk.backend.repository.BloqueioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class BloqueioService {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

    private final BloqueioRepository bloqueioRepository;

    public BloqueioService(BloqueioRepository bloqueioRepository) {
        this.bloqueioRepository = bloqueioRepository;
    }

    public List<BloqueioResponse> listarAtuaisEFuturos() {
        return bloqueioRepository.findByFimAfterOrderByInicioAsc(LocalDateTime.now(ZONA)).stream()
                .map(BloqueioResponse::de)
                .toList();
    }

    public BloqueioResponse criar(CriarBloqueioRequest req) {
        if (!req.fim().isAfter(req.inicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O fim do bloqueio deve ser depois do início.");
        }
        if (!req.fim().isAfter(LocalDateTime.now(ZONA))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Esse período já passou.");
        }

        String motivo = req.motivo() == null || req.motivo().isBlank() ? null : req.motivo().trim();
        Bloqueio bloqueio = new Bloqueio(req.inicio(), req.fim(), motivo);
        return BloqueioResponse.de(bloqueioRepository.save(bloqueio));
    }

    public void remover(Long id) {
        Bloqueio bloqueio = bloqueioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Bloqueio não encontrado."));
        bloqueioRepository.delete(bloqueio);
    }
}