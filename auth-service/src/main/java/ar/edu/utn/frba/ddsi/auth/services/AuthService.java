package ar.edu.utn.frba.ddsi.auth.services;

import ar.edu.utn.frba.ddsi.auth.domain.Usuario;
import ar.edu.utn.frba.ddsi.auth.dto.request.RequestDTO;
import ar.edu.utn.frba.ddsi.auth.dto.response.ResponseDTO;
import ar.edu.utn.frba.ddsi.auth.exception.MailYaRegistradoException;
import ar.edu.utn.frba.ddsi.auth.repository.UsuarioRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthService {

    private UsuarioRepository repository;

    public ResponseDTO crearUsuario(RequestDTO request) {
        if(repository.existsByMail(request.mail())){
            throw new MailYaRegistradoException("El mail ya se encuentra registrado");
        }

        Usuario usuario = new Usuario(request.mail(),request.password(),request.rol());

        repository.save(usuario);

        return new ResponseDTO(usuario.getUuid(),usuario.getMail(), usuario.getRol());
    }

}
