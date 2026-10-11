package ar.edu.utn.frba.ddsi.auth.services;

import ar.edu.utn.frba.ddsi.auth.domain.Usuario;
import ar.edu.utn.frba.ddsi.auth.dto.request.RequestDTO;
import ar.edu.utn.frba.ddsi.auth.dto.response.ResponseDTO;
import ar.edu.utn.frba.ddsi.auth.enums.Rol;
import ar.edu.utn.frba.ddsi.auth.exception.MailYaRegistradoException;
import ar.edu.utn.frba.ddsi.auth.repository.UsuarioRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@AllArgsConstructor
public class AuthService {

    private UsuarioRepository repository;
    private PasswordEncoder encoder;


    public ResponseDTO crearBeneficiaria(RequestDTO request){
        return crearUsuario(request,Rol.BENEFICIARIA);
    }

    public ResponseDTO crearDonante(RequestDTO request){
        return crearUsuario(request,Rol.DONANTE);
    }

    private ResponseDTO crearUsuario(RequestDTO request, Rol rol) {
        String mailNormalizado = request.mail().trim().toLowerCase(Locale.ROOT);

        if(repository.existsByMail(mailNormalizado)){
            throw new MailYaRegistradoException("El mail ya se encuentra registrado");
        }

        Usuario usuario = new Usuario(mailNormalizado,encoder.encode(request.password()),rol);

        repository.save(usuario);

        return new ResponseDTO(usuario.getUuid(),usuario.getMail(), usuario.getRol());
    }

}
