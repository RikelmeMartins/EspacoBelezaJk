package br.com.espacobelezajk.backend.controller;

import br.com.espacobelezajk.backend.dto.CriarHorarioRequest;
import br.com.espacobelezajk.backend.dto.HorarioResponse;
import br.com.espacobelezajk.backend.service.HorarioTrabalhoService;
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
@RequestMapping("/api/admin/horarios")
public class HorarioAdminController {

    private final HorarioTrabalhoService horarioTrabalhoService;

    public HorarioAdminController(HorarioTrabalhoService horarioTrabalhoService) {
        this.horarioTrabalhoService = horarioTrabalhoService;
    }

    @GetMapping
    public List<HorarioResponse> listar() {
        return horarioTrabalhoService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HorarioResponse criar(@Valid @RequestBody CriarHorarioRequest req) {
        return horarioTrabalhoService.criar(req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        horarioTrabalhoService.remover(id);
    }
}