package br.com.espacobelezajk.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LimiteLoginService {

    private static final int MAXIMO = 5;
    private static final Duration JANELA = Duration.ofMinutes(15);

    private record Tentativas(int total, Instant inicio) {
    }

    private final Map<String, Tentativas> porIp = new ConcurrentHashMap<>();
    private final Clock relogio;

    @Autowired
    public LimiteLoginService() {
        this(Clock.systemUTC());
    }

    LimiteLoginService(Clock relogio) {
        this.relogio = relogio;
    }

    public void registrarTentativa(String ip) {
        Instant agora = relogio.instant();
        porIp.values().removeIf(t -> !agora.isBefore(t.inicio().plus(JANELA)));

        Tentativas atual = porIp.merge(ip, new Tentativas(1, agora),
                (anterior, nova) -> new Tentativas(anterior.total() + 1, anterior.inicio()));

        if (atual.total() > MAXIMO) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Muitas tentativas. Aguarde 15 minutos e tente de novo.");
        }
    }

    public void limpar(String ip) {
        porIp.remove(ip);
    }
}