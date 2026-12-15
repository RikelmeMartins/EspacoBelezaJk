package br.com.espacobelezajk.backend.controller;

import br.com.espacobelezajk.backend.dto.AdministradorResponse;
import br.com.espacobelezajk.backend.repository.AdministradorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin")
public class AdministradorController {

    private final AdministradorRepository administradorRepository;

    public AdministradorController(AdministradorRepository administradorRepository) {
        this.administradorRepository = administradorRepository;
    }

    @GetMapping("/eu")
    public AdministradorResponse eu(@AuthenticationPrincipal Jwt jwt) {
        return administradorRepository.findByEmail(jwt.getSubject())
                .map(a -> new AdministradorResponse(a.getNome(), a.getEmail()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Faça login para continuar."));
    }
}
