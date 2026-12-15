package br.com.espacobelezajk.backend.controller;

import br.com.espacobelezajk.backend.dto.AgendamentoResponse;
import br.com.espacobelezajk.backend.dto.CriarAgendamentoRequest;
import br.com.espacobelezajk.backend.dto.RemarcarAgendamentoRequest;
import br.com.espacobelezajk.backend.service.AgendamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    public AgendamentoController(AgendamentoService agendamentoService) {
        this.agendamentoService = agendamentoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoResponse criar(@Valid @RequestBody CriarAgendamentoRequest req) {
        return agendamentoService.criar(req);
    }

    @GetMapping("/{token}")
    public AgendamentoResponse consultar(@PathVariable UUID token) {
        return agendamentoService.consultar(token);
    }

    @PatchMapping("/{token}/cancelar")
    public AgendamentoResponse cancelar(@PathVariable UUID token) {
        return agendamentoService.cancelar(token);
    }

    @PatchMapping("/{token}/remarcar")
    public AgendamentoResponse remarcar(@PathVariable UUID token,
                                        @Valid @RequestBody RemarcarAgendamentoRequest req) {
        return agendamentoService.remarcar(token, req);
    }

}