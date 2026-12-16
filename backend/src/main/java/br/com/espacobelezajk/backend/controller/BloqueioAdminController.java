package br.com.espacobelezajk.backend.controller;

import br.com.espacobelezajk.backend.dto.BloqueioResponse;
import br.com.espacobelezajk.backend.dto.CriarBloqueioRequest;
import br.com.espacobelezajk.backend.service.BloqueioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/bloqueios")
public class BloqueioAdminController {

    private final BloqueioService bloqueioService;

    public BloqueioAdminController(BloqueioService bloqueioService) {
        this.bloqueioService = bloqueioService;
    }

    @GetMapping
    public List<BloqueioResponse> listar() {
        return bloqueioService.listarAtuaisEFuturos();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BloqueioResponse criar(@Valid @RequestBody CriarBloqueioRequest req) {
        return bloqueioService.criar(req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        bloqueioService.remover(id);
    }
}