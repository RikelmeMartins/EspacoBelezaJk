package br.com.espacobelezajk.backend.controller;

import br.com.espacobelezajk.backend.dto.SalvarServicoRequest;
import br.com.espacobelezajk.backend.dto.ServicoResponse;
import br.com.espacobelezajk.backend.service.ServicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/servicos")
public class ServicoAdminController {

    private final ServicoService servicoService;

    public ServicoAdminController(ServicoService servicoService) {
        this.servicoService = servicoService;
    }

    @GetMapping
    public List<ServicoResponse> listar() {
        return servicoService.listarTodos();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServicoResponse criar(@Valid @RequestBody SalvarServicoRequest req) {
        return servicoService.criar(req);
    }

    @PutMapping("/{id}")
    public ServicoResponse editar(@PathVariable Long id, @Valid @RequestBody SalvarServicoRequest req) {
        return servicoService.editar(id, req);
    }

    @PatchMapping("/{id}/desativar")
    public ServicoResponse desativar(@PathVariable Long id) {
        return servicoService.mudarAtivo(id, false);
    }

    @PatchMapping("/{id}/ativar")
    public ServicoResponse ativar(@PathVariable Long id) {
        return servicoService.mudarAtivo(id, true);
    }
}