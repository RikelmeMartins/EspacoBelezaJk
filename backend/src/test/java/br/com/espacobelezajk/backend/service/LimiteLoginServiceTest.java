package br.com.espacobelezajk.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LimiteLoginServiceTest {

    private static final Instant INICIO = Instant.parse("2026-01-01T12:00:00Z");

    private final Clock relogio = mock(Clock.class);
    private final LimiteLoginService limite = new LimiteLoginService(relogio);

    @BeforeEach
    void gastarAsCincoTentativas() {
        when(relogio.instant()).thenReturn(INICIO);
        for (int i = 0; i < 5; i++) {
            limite.registrarTentativa("10.0.0.1");
        }
    }

    @Test
    void bloqueiaASextaTentativa() {
        assertThrows(ResponseStatusException.class, () -> limite.registrarTentativa("10.0.0.1"));
    }

    @Test
    void naoBloqueiaOutroIp() {
        assertDoesNotThrow(() -> limite.registrarTentativa("10.0.0.2"));
    }

    @Test
    void liberaDepoisDeQuinzeMinutos() {
        when(relogio.instant()).thenReturn(INICIO.plus(Duration.ofMinutes(15)));

        assertDoesNotThrow(() -> limite.registrarTentativa("10.0.0.1"));
    }

    @Test
    void loginCertoZeraAContagem() {
        limite.limpar("10.0.0.1");

        assertDoesNotThrow(() -> limite.registrarTentativa("10.0.0.1"));
    }
}