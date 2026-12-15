package br.com.espacobelezajk.backend.config;

import br.com.espacobelezajk.backend.entity.Administrador;
import br.com.espacobelezajk.backend.repository.AdministradorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class CriarAdministrador implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CriarAdministrador.class);

    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;
    private final String nome;
    private final String email;
    private final String senha;

    public CriarAdministrador(AdministradorRepository administradorRepository,
                              PasswordEncoder passwordEncoder,
                              @Value("${app.admin.nome}") String nome,
                              @Value("${app.admin.email}") String email,
                              @Value("${app.admin.senha}") String senha) {
        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (administradorRepository.count() > 0) {
            return;
        }
        if (email.isBlank() || senha.isBlank()) {
            log.warn("Nenhuma administradora cadastrada. Defina ADMIN_EMAIL e ADMIN_SENHA.");
            return;
        }
        administradorRepository.save(new Administrador(
                nome, email.trim().toLowerCase(), passwordEncoder.encode(senha)));
        log.info("Administradora criada.");
    }
}