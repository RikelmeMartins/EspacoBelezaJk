package br.com.espacobelezajk.backend.service;

import br.com.espacobelezajk.backend.config.JwtConfig;
import br.com.espacobelezajk.backend.entity.Administrador;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;

import javax.crypto.SecretKey;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TokenServiceTest {

    private final JwtConfig config = new JwtConfig();
    private final SecretKey chave = config.chaveJwt("segredo-usado-somente-nos-testes-123");
    private final TokenService tokenService = new TokenService(config.jwtEncoder(chave));
    private final Administrador dona = new Administrador("Dona", "dona@teste.com", "hash");

    @Test
    void geraTokenComOEmailDaDona() {
        Jwt jwt = config.jwtDecoder(chave).decode(tokenService.gerar(dona));

        assertEquals("dona@teste.com", jwt.getSubject());
    }

    @Test
    void recusaTokenAssinadoComOutraChave() {
        SecretKey outraChave = config.chaveJwt("outro-segredo-diferente-do-primeiro-456");
        String token = tokenService.gerar(dona);

        assertThrows(JwtException.class, () -> config.jwtDecoder(outraChave).decode(token));
    }
}