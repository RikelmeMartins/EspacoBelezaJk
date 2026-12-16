package br.com.espacobelezajk.backend.controller;

import br.com.espacobelezajk.backend.config.JwtConfig;
import br.com.espacobelezajk.backend.config.SecurityConfig;
import br.com.espacobelezajk.backend.entity.HorarioTrabalho;
import br.com.espacobelezajk.backend.repository.HorarioTrabalhoRepository;
import br.com.espacobelezajk.backend.service.HorarioTrabalhoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HorarioAdminController.class)
@Import({SecurityConfig.class, JwtConfig.class, HorarioTrabalhoService.class})
@TestPropertySource(properties = "app.jwt.secret=segredo-usado-somente-nos-testes-123")
class HorarioAdminTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private HorarioTrabalhoRepository horarioTrabalhoRepository;

    @BeforeEach
    void segundaDeManhaJaCadastrada() {
        HorarioTrabalho manha = new HorarioTrabalho(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(12, 0));
        when(horarioTrabalhoRepository.findByDiaSemanaOrderByHoraInicioAsc((short) 1)).thenReturn(List.of(manha));
        when(horarioTrabalhoRepository.save(any())).thenAnswer(chamada -> {
            HorarioTrabalho salvo = chamada.getArgument(0);
            ReflectionTestUtils.setField(salvo, "id", 10L);
            return salvo;
        });
    }

    @Test
    void semTokenNaoVe() throws Exception {
        mvc.perform(get("/api/admin/horarios")).andExpect(status().isUnauthorized());
    }

    @Test
    void cadastraPeriodoDaTarde() throws Exception {
        cadastrar(1, "13:00", "18:00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.diaSemana").value(1))
                .andExpect(jsonPath("$.horaInicio").value("13:00"))
                .andExpect(jsonPath("$.horaFim").value("18:00"));
    }

    @Test
    void aceitaPeriodoQueComecaQuandoOOutroTermina() throws Exception {
        cadastrar(1, "12:00", "13:00").andExpect(status().isCreated());
    }

    @Test
    void recusaPeriodoQueCruzaComOutro() throws Exception {
        cadastrar(1, "11:00", "14:00").andExpect(status().isConflict());
    }

    @Test
    void recusaFimAntesDoInicio() throws Exception {
        cadastrar(1, "18:00", "13:00").andExpect(status().isBadRequest());
    }

    @Test
    void recusaDiaInvalido() throws Exception {
        cadastrar(8, "13:00", "18:00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes.diaSemana").exists());
    }

    @Test
    void removeHorario() throws Exception {
        HorarioTrabalho sabado = new HorarioTrabalho(DayOfWeek.SATURDAY, LocalTime.of(9, 0), LocalTime.of(13, 0));
        when(horarioTrabalhoRepository.findById(5L)).thenReturn(Optional.of(sabado));

        mvc.perform(delete("/api/admin/horarios/5").with(jwt())).andExpect(status().isNoContent());

        verify(horarioTrabalhoRepository).delete(sabado);
    }

    @Test
    void removerInexistenteDevolve404() throws Exception {
        mvc.perform(delete("/api/admin/horarios/99").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Horário não encontrado."));

        verify(horarioTrabalhoRepository, never()).delete(any());
    }

    private ResultActions cadastrar(int dia, String inicio, String fim) throws Exception {
        String corpo = "{\"diaSemana\":%d,\"horaInicio\":\"%s\",\"horaFim\":\"%s\"}".formatted(dia, inicio, fim);
        return mvc.perform(post("/api/admin/horarios").with(jwt())
                .contentType(MediaType.APPLICATION_JSON).content(corpo));
    }
}