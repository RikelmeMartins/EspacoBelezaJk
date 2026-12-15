package br.com.espacobelezajk.backend.service;

import br.com.espacobelezajk.backend.dto.LoginRequest;
import br.com.espacobelezajk.backend.dto.LoginResponse;
import br.com.espacobelezajk.backend.entity.Administrador;
import br.com.espacobelezajk.backend.repository.AdministradorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LoginService {

    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public LoginService(AdministradorRepository administradorRepository,
                        PasswordEncoder passwordEncoder,
                        TokenService tokenService) {
        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public LoginResponse entrar(LoginRequest req) {
        Administrador administrador = administradorRepository
                .findByEmail(req.email().trim().toLowerCase())
                .filter(a -> passwordEncoder.matches(req.senha(), a.getSenhaHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "E-mail ou senha incorretos."));

        return new LoginResponse(tokenService.gerar(administrador), administrador.getNome());
    }
}