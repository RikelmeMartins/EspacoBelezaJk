package br.com.espacobelezajk.backend.controller;

import br.com.espacobelezajk.backend.config.JwtConfig;
import br.com.espacobelezajk.backend.config.SecurityConfig;
import br.com.espacobelezajk.backend.entity.Agendamento;
import br.com.espacobelezajk.backend.entity.Servico;
import br.com.espacobelezajk.backend.entity.StatusAgendamento;
import br.com.espacobelezajk.backend.repository.AgendamentoRepository;
import br.com.espacobelezajk.backend.service.RelatorioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RelatorioAdminController.class)
@Import({SecurityConfig.class, JwtConfig.class, RelatorioService.class})
@TestPropertySource(properties = "app.jwt.secret=segredo-usado-somente-nos-testes-123")
class RelatorioAdminTest {

    private static final LocalDateTime DIA_1 = LocalDateTime.of(2020, 1, 1, 0, 0);

    private final Servico manicure = servico(1L, "Manicure", "35.00");
    private final Servico pedicure = servico(2L, "Pedicure", "40.50");

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AgendamentoRepository agendamentoRepository;

    @Test
    void semTokenNaoVe() throws Exception {
        mvc.perform(get("/api/admin/relatorio").param("inicio", "2020-01-01").param("fim", "2020-01-31"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void somaSomenteOsConcluidos() throws Exception {
        when(agendamentoRepository.buscarAgendaDoPeriodo(DIA_1, DIA_1.plusDays(31))).thenReturn(List.of(
                agendamento(manicure, 9, StatusAgendamento.CONCLUIDO),
                agendamento(pedicure, 10, StatusAgendamento.CONCLUIDO),
                agendamento(manicure, 11, StatusAgendamento.FALTOU),
                agendamento(manicure, 12, StatusAgendamento.CANCELADO),
                agendamento(manicure, 13, StatusAgendamento.AGENDADO)));

        gerar("2020-01-01", "2020-01-31")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.faturamento").value(75.5))
                .andExpect(jsonPath("$.concluidos").value(2))
                .andExpect(jsonPath("$.faltas").value(1))
                .andExpect(jsonPath("$.cancelados").value(1))
                .andExpect(jsonPath("$.pendentes").value(1));
    }

    @Test
    void separaPorServicoDoMaiorParaOMenor() throws Exception {
        when(agendamentoRepository.buscarAgendaDoPeriodo(DIA_1, DIA_1.plusDays(31))).thenReturn(List.of(
                agendamento(pedicure, 9, StatusAgendamento.CONCLUIDO),
                agendamento(manicure, 10, StatusAgendamento.CONCLUIDO),
                agendamento(manicure, 11, StatusAgendamento.CONCLUIDO),
                agendamento(pedicure, 12, StatusAgendamento.CANCELADO)));

        gerar("2020-01-01", "2020-01-31")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.porServico.length()").value(2))
                .andExpect(jsonPath("$.porServico[0].servico").value("Manicure"))
                .andExpect(jsonPath("$.porServico[0].quantidade").value(2))
                .andExpect(jsonPath("$.porServico[0].total").value(70.0))
                .andExpect(jsonPath("$.porServico[1].servico").value("Pedicure"))
                .andExpect(jsonPath("$.porServico[1].quantidade").value(1))
                .andExpect(jsonPath("$.porServico[1].total").value(40.5));
    }

    @Test
    void periodoVazioDevolveZero() throws Exception {
        gerar("2020-01-01", "2020-01-31")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.faturamento").value(0))
                .andExpect(jsonPath("$.concluidos").value(0))
                .andExpect(jsonPath("$.porServico").isEmpty());
    }

    @Test
    void recusaPeriodoInvalido() throws Exception {
        gerar("2020-01-31", "2020-01-01").andExpect(status().isBadRequest());
        gerar("2020-01-01", "2021-12-31").andExpect(status().isBadRequest());
    }

    private static Servico servico(Long id, String nome, String preco) {
        Servico servico = new Servico(nome, 60, new BigDecimal(preco));
        ReflectionTestUtils.setField(servico, "id", id);
        return servico;
    }

    private Agendamento agendamento(Servico servico, int hora, StatusAgendamento statusAtual) {
        Agendamento agendamento = new Agendamento("Maria", "11999990000", servico, DIA_1.withHour(hora));
        agendamento.setStatus(statusAtual);
        return agendamento;
    }

    private ResultActions gerar(String inicio, String fim) throws Exception {
        return mvc.perform(get("/api/admin/relatorio").param("inicio", inicio).param("fim", fim).with(jwt()));
    }
}