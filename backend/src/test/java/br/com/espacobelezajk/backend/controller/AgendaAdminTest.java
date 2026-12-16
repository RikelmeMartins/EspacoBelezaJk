package br.com.espacobelezajk.backend.controller;

import br.com.espacobelezajk.backend.config.JwtConfig;
import br.com.espacobelezajk.backend.config.SecurityConfig;
import br.com.espacobelezajk.backend.entity.Agendamento;
import br.com.espacobelezajk.backend.entity.Servico;
import br.com.espacobelezajk.backend.entity.StatusAgendamento;
import br.com.espacobelezajk.backend.repository.AgendamentoRepository;
import br.com.espacobelezajk.backend.service.AgendaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AgendaAdminController.class)
@Import({SecurityConfig.class, JwtConfig.class, AgendaService.class})
@TestPropertySource(properties = "app.jwt.secret=segredo-usado-somente-nos-testes-123")
class AgendaAdminTest {

    private static final LocalDateTime DIA_10 = LocalDateTime.of(2099, 1, 10, 0, 0);
    private static final LocalDateTime JA_PASSOU = LocalDateTime.of(2020, 1, 10, 9, 0);
    private static final LocalDateTime AINDA_VAI_SER = LocalDateTime.of(2099, 1, 10, 9, 0);

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AgendamentoRepository agendamentoRepository;

    @Test
    void semTokenNaoVe() throws Exception {
        mvc.perform(get("/api/admin/agenda").param("inicio", "2099-01-10"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mostraAgendaDeUmDia() throws Exception {
        Servico manicure = new Servico("Manicure", 60, new BigDecimal("35.00"));
        Agendamento maria = new Agendamento("Maria", "11999990000", manicure, DIA_10.withHour(9));
        when(agendamentoRepository.buscarAgendaDoPeriodo(DIA_10, DIA_10.plusDays(1))).thenReturn(List.of(maria));

        mvc.perform(get("/api/admin/agenda").param("inicio", "2099-01-10").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clienteNome").value("Maria"))
                .andExpect(jsonPath("$[0].servico").value("Manicure"))
                .andExpect(jsonPath("$[0].hora").value("09:00"))
                .andExpect(jsonPath("$[0].status").value("AGENDADO"));
    }

    @Test
    void periodoIncluiOUltimoDia() throws Exception {
        mvc.perform(get("/api/admin/agenda")
                        .param("inicio", "2099-01-10").param("fim", "2099-01-16").with(jwt()))
                .andExpect(status().isOk());

        verify(agendamentoRepository).buscarAgendaDoPeriodo(DIA_10, DIA_10.plusDays(7));
    }

    @Test
    void recusaFimAntesDoInicio() throws Exception {
        mvc.perform(get("/api/admin/agenda")
                        .param("inicio", "2099-01-10").param("fim", "2099-01-09").with(jwt()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void limitaA31Dias() throws Exception {
        mvc.perform(get("/api/admin/agenda")
                        .param("inicio", "2099-01-01").param("fim", "2099-01-31").with(jwt()))
                .andExpect(status().isOk());

        mvc.perform(get("/api/admin/agenda")
                        .param("inicio", "2099-01-01").param("fim", "2099-02-01").with(jwt()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void concluiAtendimento() throws Exception {
        existe(JA_PASSOU, StatusAgendamento.AGENDADO);

        mvc.perform(patch("/api/admin/agenda/1/concluir").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDO"));
    }

    @Test
    void corrigeConcluidoParaFalta() throws Exception {
        existe(JA_PASSOU, StatusAgendamento.CONCLUIDO);

        mvc.perform(patch("/api/admin/agenda/1/falta").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FALTOU"));
    }

    @Test
    void naoConcluiAntesDeComecar() throws Exception {
        existe(AINDA_VAI_SER, StatusAgendamento.AGENDADO);

        mvc.perform(patch("/api/admin/agenda/1/concluir").with(jwt()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Esse atendimento ainda não começou."));
    }

    @Test
    void naoConcluiCancelado() throws Exception {
        existe(JA_PASSOU, StatusAgendamento.CANCELADO);

        mvc.perform(patch("/api/admin/agenda/1/concluir").with(jwt())).andExpect(status().isConflict());
    }

    @Test
    void cancelaAgendado() throws Exception {
        existe(AINDA_VAI_SER, StatusAgendamento.AGENDADO);

        mvc.perform(patch("/api/admin/agenda/1/cancelar").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));
    }

    @Test
    void naoCancelaConcluido() throws Exception {
        existe(JA_PASSOU, StatusAgendamento.CONCLUIDO);

        mvc.perform(patch("/api/admin/agenda/1/cancelar").with(jwt())).andExpect(status().isConflict());
    }

    @Test
    void agendamentoInexistenteDevolve404() throws Exception {
        mvc.perform(patch("/api/admin/agenda/99/concluir").with(jwt())).andExpect(status().isNotFound());
    }

    private void existe(LocalDateTime inicio, StatusAgendamento statusAtual) {
        Servico manicure = new Servico("Manicure", 60, new BigDecimal("35.00"));
        Agendamento agendamento = new Agendamento("Maria", "11999990000", manicure, inicio);
        agendamento.setStatus(statusAtual);
        when(agendamentoRepository.findById(1L)).thenReturn(Optional.of(agendamento));
    }
}