package ar.edu.utn.frba.ddsi.auth.config;

import ar.edu.utn.frba.ddsi.auth.domain.Usuario;
import ar.edu.utn.frba.ddsi.auth.enums.Rol;
import ar.edu.utn.frba.ddsi.auth.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdministradorInicial implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.mail:admin@donatrack.com}")
    private String mail;

    @Value("${admin.password:admin1234}")
    private String password;

    public AdministradorInicial(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.findByMail(mail).isPresent()) {
            return;
        }
        usuarioRepository.save(new Usuario(mail, passwordEncoder.encode(password), Rol.ADMIN, null));
    }
}
