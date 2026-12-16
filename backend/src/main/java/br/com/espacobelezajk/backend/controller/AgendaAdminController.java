package br.com.espacobelezajk.backend.controller;

import br.com.espacobelezajk.backend.dto.AgendamentoResponse;
import br.com.espacobelezajk.backend.service.AgendaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/agenda")
public class AgendaAdminController {

    private final AgendaService agendaService;

    public AgendaAdminController(AgendaService agendaService) {
        this.agendaService = agendaService;
    }

    @GetMapping
    public List<AgendamentoResponse> listar(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return agendaService.listar(inicio, fim);
    }

    @PatchMapping("/{id}/concluir")
    public AgendamentoResponse concluir(@PathVariable Long id) {
        return agendaService.concluir(id);
    }

    @PatchMapping("/{id}/falta")
    public AgendamentoResponse marcarFalta(@PathVariable Long id) {
        return agendaService.marcarFalta(id);
    }

    @PatchMapping("/{id}/cancelar")
    public AgendamentoResponse cancelar(@PathVariable Long id) {
        return agendaService.cancelar(id);
    }
}