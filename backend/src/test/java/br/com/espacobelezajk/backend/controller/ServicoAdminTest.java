package br.com.espacobelezajk.backend.controller;

import br.com.espacobelezajk.backend.config.JwtConfig;
import br.com.espacobelezajk.backend.config.SecurityConfig;
import br.com.espacobelezajk.backend.entity.Servico;
import br.com.espacobelezajk.backend.repository.ServicoRepository;
import br.com.espacobelezajk.backend.service.ServicoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ServicoAdminController.class)
@Import({SecurityConfig.class, JwtConfig.class, ServicoService.class})
@TestPropertySource(properties = "app.jwt.secret=segredo-usado-somente-nos-testes-123")
class ServicoAdminTest {

    private static final String MANICURE = "{\"nome\":\"Manicure\",\"duracaoMin\":60,\"preco\":35.00}";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ServicoRepository servicoRepository;

    @Test
    void semTokenNaoCadastra() throws Exception {
        mvc.perform(post("/api/admin/servicos")
                        .contentType(MediaType.APPLICATION_JSON).content(MANICURE))
                .andExpect(status().isUnauthorized());

        verify(servicoRepository, never()).save(any());
    }

    @Test
    void cadastraServico() throws Exception {
        when(servicoRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        mvc.perform(post("/api/admin/servicos").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON).content(MANICURE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Manicure"))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void recusaDadosInvalidos() throws Exception {
        mvc.perform(post("/api/admin/servicos").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"duracaoMin\":0,\"preco\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes.nome").exists())
                .andExpect(jsonPath("$.detalhes.duracaoMin").exists())
                .andExpect(jsonPath("$.detalhes.preco").exists());

        verify(servicoRepository, never()).save(any());
    }

    @Test
    void editaServico() throws Exception {
        when(servicoRepository.findById(1L))
                .thenReturn(Optional.of(new Servico("Antigo", 30, new BigDecimal("20.00"))));

        mvc.perform(put("/api/admin/servicos/1").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON).content(MANICURE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Manicure"))
                .andExpect(jsonPath("$.duracaoMin").value(60))
                .andExpect(jsonPath("$.preco").value(35.0));
    }

    @Test
    void desativaEReativa() throws Exception {
        when(servicoRepository.findById(1L))
                .thenReturn(Optional.of(new Servico("Manicure", 60, new BigDecimal("35.00"))));

        mvc.perform(patch("/api/admin/servicos/1/desativar").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        mvc.perform(patch("/api/admin/servicos/1/ativar").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void servicoInexistenteDevolve404() throws Exception {
        mvc.perform(patch("/api/admin/servicos/99/desativar").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Serviço não encontrado."));
    }
}