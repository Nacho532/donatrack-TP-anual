package ar.edu.utn.frba.ddsi.auth.services;

import ar.edu.utn.frba.ddsi.auth.domain.Usuario;
import ar.edu.utn.frba.ddsi.auth.dto.request.LoginRequestDTO;
import ar.edu.utn.frba.ddsi.auth.dto.response.LoginResponseDTO;
import ar.edu.utn.frba.ddsi.auth.dto.request.RequestDTO;
import ar.edu.utn.frba.ddsi.auth.enums.Rol;
import ar.edu.utn.frba.ddsi.auth.exception.CredencialesInvalidasException;
import ar.edu.utn.frba.ddsi.auth.exception.MailYaRegistradoException;
import ar.edu.utn.frba.ddsi.auth.repository.UsuarioRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;

@Service
@AllArgsConstructor
public class AuthService {

    private UsuarioRepository repository;
    private PasswordEncoder encoder;
    private JwtService jwtService;


    public LoginResponseDTO crearBeneficiaria(RequestDTO request){
        return crearUsuario(request,Rol.BENEFICIARIA);
    }

    public LoginResponseDTO crearDonante(RequestDTO request){
        return crearUsuario(request,Rol.DONANTE);
    }

    private LoginResponseDTO crearUsuario(RequestDTO request, Rol rol) {
        String mailNormalizado = normalizarMail(request.mail());

        if(repository.existsByMail(mailNormalizado)){
            throw new MailYaRegistradoException("El mail ya se encuentra registrado");
        }

        Usuario usuario = new Usuario(mailNormalizado,encoder.encode(request.password()),rol, request.usuarioId());

        repository.save(usuario);

        String token = jwtService.generateToken(usuario);
        return new LoginResponseDTO(token,usuario.getMail(),usuario.getRol(),usuario.getUsuarioId());
    }

    public LoginResponseDTO loggearUsuario(LoginRequestDTO requestLogin){
        String mailNormalizado = normalizarMail(requestLogin.mail());


        Optional<Usuario> usuarioOpcional = repository.findByMail(mailNormalizado);

        if(usuarioOpcional.isEmpty()){
            throw new CredencialesInvalidasException();
        }

        Usuario usuario = usuarioOpcional.get();

        if(!encoder.matches(requestLogin.password(),usuario.getHashPassword())){
            throw new CredencialesInvalidasException();
        }

        String token = jwtService.generateToken(usuario);
        return new LoginResponseDTO(token,usuario.getMail(),usuario.getRol(),usuario.getUsuarioId());
    }

    private String normalizarMail(String mail){
        return mail.trim().toLowerCase(Locale.ROOT);
    }
}
