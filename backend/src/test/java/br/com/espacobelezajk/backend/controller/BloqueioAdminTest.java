package br.com.espacobelezajk.backend.controller;

import br.com.espacobelezajk.backend.config.JwtConfig;
import br.com.espacobelezajk.backend.config.SecurityConfig;
import br.com.espacobelezajk.backend.entity.Bloqueio;
import br.com.espacobelezajk.backend.repository.BloqueioRepository;
import br.com.espacobelezajk.backend.service.BloqueioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BloqueioAdminController.class)
@Import({SecurityConfig.class, JwtConfig.class, BloqueioService.class})
@TestPropertySource(properties = "app.jwt.secret=segredo-usado-somente-nos-testes-123")
class BloqueioAdminTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private BloqueioRepository bloqueioRepository;

    @BeforeEach
    void preparar() {
        when(bloqueioRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));
    }

    @Test
    void semTokenNaoVe() throws Exception {
        mvc.perform(get("/api/admin/bloqueios")).andExpect(status().isUnauthorized());
    }

    @Test
    void criaBloqueio() throws Exception {
        criar("2099-12-24T00:00", "2099-12-26T00:00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inicio").value("2099-12-24T00:00"))
                .andExpect(jsonPath("$.fim").value("2099-12-26T00:00"))
                .andExpect(jsonPath("$.motivo").value("Natal"));
    }

    @Test
    void recusaFimAntesDoInicio() throws Exception {
        criar("2099-12-26T00:00", "2099-12-24T00:00").andExpect(status().isBadRequest());
    }

    @Test
    void recusaPeriodoQueJaPassou() throws Exception {
        criar("2020-12-24T00:00", "2020-12-26T00:00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Esse período já passou."));
    }

    @Test
    void removeBloqueio() throws Exception {
        Bloqueio natal = new Bloqueio(LocalDateTime.of(2099, 12, 24, 0, 0),
                LocalDateTime.of(2099, 12, 26, 0, 0), "Natal");
        when(bloqueioRepository.findById(5L)).thenReturn(Optional.of(natal));

        mvc.perform(delete("/api/admin/bloqueios/5").with(jwt())).andExpect(status().isNoContent());

        verify(bloqueioRepository).delete(natal);
    }

    @Test
    void removerInexistenteDevolve404() throws Exception {
        mvc.perform(delete("/api/admin/bloqueios/99").with(jwt())).andExpect(status().isNotFound());
    }

    private ResultActions criar(String inicio, String fim) throws Exception {
        String corpo = "{\"inicio\":\"%s\",\"fim\":\"%s\",\"motivo\":\" Natal \"}".formatted(inicio, fim);
        return mvc.perform(post("/api/admin/bloqueios").with(jwt())
                .contentType(MediaType.APPLICATION_JSON).content(corpo));
    }
}