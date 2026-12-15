package br.com.espacobelezajk.backend.controller;

import br.com.espacobelezajk.backend.config.JwtConfig;
import br.com.espacobelezajk.backend.config.SecurityConfig;
import br.com.espacobelezajk.backend.entity.Administrador;
import br.com.espacobelezajk.backend.repository.AdministradorRepository;
import br.com.espacobelezajk.backend.service.LoginService;
import br.com.espacobelezajk.backend.service.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import br.com.espacobelezajk.backend.service.LimiteLoginService;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({LoginController.class, AdministradorController.class})
@Import({SecurityConfig.class, JwtConfig.class, TokenService.class, LoginService.class, LimiteLoginService.class})
@TestPropertySource(properties = "app.jwt.secret=segredo-usado-somente-nos-testes-123")
class AcessoAdminTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private AdministradorRepository administradorRepository;

    private Administrador dona;

    @BeforeEach
    void preparar() {
        dona = new Administrador("Dona", "dona@teste.com", passwordEncoder.encode("senha-de-teste"));
        when(administradorRepository.findByEmail("dona@teste.com")).thenReturn(Optional.of(dona));
    }

    @Test
    void semTokenNaoEntra() throws Exception {
        mvc.perform(get("/api/admin/eu"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Faça login para continuar."));
    }

    @Test
    void tokenInvalidoNaoEntra() throws Exception {
        mvc.perform(get("/api/admin/eu").header("Authorization", "Bearer token-inventado"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Faça login para continuar."));
    }

    @Test
    void comTokenEntra() throws Exception {
        mvc.perform(get("/api/admin/eu").header("Authorization", "Bearer " + tokenService.gerar(dona)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("dona@teste.com"));
    }

    @Test
    void loginCorretoDevolveToken() throws Exception {
        mvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"dona@teste.com\",\"senha\":\"senha-de-teste\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void senhaErradaNaoEntra() throws Exception {
        mvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"dona@teste.com\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("E-mail ou senha incorretos."));
    }

    @Test
    void bloqueiaDepoisDeCincoTentativas() throws Exception {
        String corpo = "{\"email\":\"dona@teste.com\",\"senha\":\"errada\"}";

        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/login").remoteAddress("10.0.0.9")
                            .contentType(MediaType.APPLICATION_JSON).content(corpo))
                    .andExpect(status().isUnauthorized());
        }

        mvc.perform(post("/api/login").remoteAddress("10.0.0.9")
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isTooManyRequests());
    }
}