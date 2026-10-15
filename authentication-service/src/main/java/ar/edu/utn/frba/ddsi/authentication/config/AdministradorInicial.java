package ar.edu.utn.frba.ddsi.authentication.config;

import ar.edu.utn.frba.ddsi.authentication.models.factories.UsuarioFactory;
import ar.edu.utn.frba.ddsi.authentication.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Crea la persona administradora inicial al arrancar, si todavía no existe (req. 4: login de administradores). */
@Component
public class AdministradorInicial implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioFactory usuarioFactory;
    private final String email;
    private final String password;

    public AdministradorInicial(UsuarioRepository usuarioRepository, UsuarioFactory usuarioFactory,
                                @Value("${admin.email}") String email,
                                @Value("${admin.password}") String password) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioFactory = usuarioFactory;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByEmail(UsuarioFactory.normalizarEmail(email))) {
            usuarioRepository.save(usuarioFactory.crearAdmin(email, password));
        }
    }
}
