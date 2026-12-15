package br.com.espacobelezajk.backend.controller;

import br.com.espacobelezajk.backend.dto.LoginRequest;
import br.com.espacobelezajk.backend.dto.LoginResponse;
import br.com.espacobelezajk.backend.service.LoginService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/login")
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping
    public LoginResponse entrar(@Valid @RequestBody LoginRequest req, HttpServletRequest http) {
        return loginService.entrar(req, http.getRemoteAddr());
    }
}