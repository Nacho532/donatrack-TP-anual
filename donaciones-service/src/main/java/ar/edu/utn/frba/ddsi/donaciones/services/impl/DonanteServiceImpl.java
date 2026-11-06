package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonante;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAlta;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donanteFactory.DonanteFactory;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorImportacionDonante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroDonante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DonanteServiceImpl implements DonanteService {

    private static final Logger log = LoggerFactory.getLogger(DonanteServiceImpl.class);

    private final DonanteRepository donanteRepository;
    private final List<ObservadorRegistroDonante> observadoresRegistro;
    private final List<ObservadorImportacionDonante> observadoresSinCuenta;

    public DonanteServiceImpl(DonanteRepository donanteRepository, List<ObservadorRegistroDonante> observadoresRegistro,
                              List<ObservadorImportacionDonante> observadoresSinCuenta) {
        this.donanteRepository = donanteRepository;
        this.observadoresRegistro = observadoresRegistro;
        this.observadoresSinCuenta = observadoresSinCuenta;
    }

    private void validateCreateRequest(DatosRecibidosDonante donante) {
        if (donante == null) throw new BusinessException("El body del registrante es obligatorio");
    }

    @Override
    public DonanteResponse getById(Long donanteId) {
        PersonaDonante donanteObtenido = getDonanteOrThrow(donanteId);
        return mapToResponse(donanteObtenido);
    }

    @Override
    public DonanteResponse getByUsuarioId(UUID usuarioId) {
        return donanteRepository.findByUsuarioId(usuarioId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("La cuenta no tiene un perfil de donante registrado."));
    }

    @Override
    public Long donanteVisible(Long donanteIdPedido, String usuarioId, String rol) {
        if (!"DONANTE".equals(rol)) {
            return donanteIdPedido; // la regla del TokenInterceptor ya decidió (ADMIN)
        }
        Long propio;
        try {
            propio = donanteRepository.findByUsuarioId(UUID.fromString(usuarioId)).map(PersonaDonante::getId).orElse(null);
        } catch (IllegalArgumentException | NullPointerException e) {
            propio = null;
        }
        if (propio == null || (donanteIdPedido != null && !donanteIdPedido.equals(propio))) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN, "Solo podés ver tus propias donaciones y tu perfil.");
        }
        return propio;
    }

    private PersonaDonante getDonanteOrThrow(Long donanteId) {
        return donanteRepository.findById(donanteId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró donante con id " + donanteId));
    }

    private DonanteResponse mapToResponse(PersonaDonante donante) {
        String nombreAMostrar;
        if (donante.getTipoPersona() == TipoPersona.HUMANA) {
            nombreAMostrar = donante.getNombre();
        } else {
            nombreAMostrar = donante.getRazonSocial();
        }
        return new DonanteResponse(
                donante.getId(),
                nombreAMostrar,
                donante.getDocumento(),
                donante.getDireccion(),
                donante.getTipoPersona(),
                emailDe(donante),
                donante.getUsuarioId() != null
        );
    }

    @Override
    public void deleteById(Long donanteId) {
        PersonaDonante donante = getDonanteOrThrow(donanteId);
        donanteRepository.delete(donante);
    }

    @Override
    public ResultadoAlta<DonanteResponse> create(DatosRecibidosDonante donanteDto) {

        validateCreateRequest(donanteDto);

        // Idempotencia: si el SSR reintenta (o reanuda un registro cortado) con la misma cuenta,
        // se devuelve el perfil que ya existe en lugar de rechazarlo por documento o email repetido.
        if (donanteDto.usuarioId() != null) {
            Optional<PersonaDonante> vinculado = donanteRepository.findByUsuarioId(donanteDto.usuarioId());
            if (vinculado.isPresent()) {
                return ResultadoAlta.existente(mapToResponse(vinculado.get()));
            }
        }

        // El documento se guarda y se compara sin puntos, guiones ni espacios, igual que en la búsqueda
        String documento = donanteDto.documento() == null
                ? null
                : donanteDto.documento().replaceAll("[.\\-\\s]", "");

        // El email no se puede repetir: va a ser el usuario de inicio de sesión
        String email = donanteDto.mediosDeContacto() == null ? null : donanteDto.mediosDeContacto().stream()
                .filter(m -> m.getMedio() == TipoMedioDeContacto.EMAIL)
                .map(MedioDeContacto::getContacto)
                .findFirst()
                .orElse(null);

        // Donante importado por CSV (o cargado por un admin) que ahora crea su cuenta: se vincula el perfil
        // existente en lugar de rechazarlo. Se exige que coincidan documento Y email para no permitir que
        // alguien se apropie de un perfil conociendo solo un DNI.
        if (donanteDto.usuarioId() != null) {
            Optional<PersonaDonante> reclamable = buscarPerfilSinCuenta(documento, email);
            if (reclamable.isPresent()) {
                return ResultadoAlta.existente(mapToResponse(vincularCuenta(reclamable.get(), donanteDto)));
            }
        }

        if (documento != null && !documento.isBlank() && !donanteRepository.findByDocumento(documento).isEmpty()) {
            throw new BusinessException("Ya existe un donante con el documento " + documento + ".");
        }
        if (email != null && !donanteRepository.findByContacto(TipoMedioDeContacto.EMAIL, email).isEmpty()) {
            throw new BusinessException("Ya existe un donante con el email " + email + ".");
        }

        PersonaDonante nuevoDonante = DonanteFactory.crearNuevoDonante(donanteDto);
        nuevoDonante.setDocumento(documento);
        PersonaDonante donanteGuardado = donanteRepository.save(nuevoDonante);
        observadoresRegistro.forEach(o -> o.donanteRegistrado(donanteGuardado));
        return ResultadoAlta.nuevo(mapToResponse(donanteGuardado));
    }

    /** Perfil sin cuenta vinculada con ese documento y ese email entre sus contactos. */
    private Optional<PersonaDonante> buscarPerfilSinCuenta(String documento, String email) {
        if (documento == null || documento.isBlank() || email == null || email.isBlank()) {
            return Optional.empty();
        }
        return donanteRepository.findByDocumento(documento).stream()
                .filter(d -> d.getUsuarioId() == null)
                .filter(d -> d.getMediosDeContacto() != null && d.getMediosDeContacto().stream()
                        .anyMatch(m -> m.getMedio() == TipoMedioDeContacto.EMAIL
                                && email.equalsIgnoreCase(m.getContacto())))
                .findFirst();
    }

    /** Vincula la cuenta al perfil existente sin pisar sus datos; solo completa el apellido si faltaba. */
    private PersonaDonante vincularCuenta(PersonaDonante perfil, DatosRecibidosDonante datos) {
        perfil.setUsuarioId(datos.usuarioId());
        if (perfil.getApellido() == null && datos.apellido() != null) {
            perfil.setApellido(datos.apellido());
        }
        return donanteRepository.save(perfil);
    }

    @Override
    public DonanteResponse update(Long donanteId, DatosRecibidosDonante donanteDto) {
        PersonaDonante existente = getDonanteOrThrow(donanteId);
        validateCreateRequest(donanteDto);
        PersonaDonante donanteActualizado = DonanteFactory.crearNuevoDonante(donanteDto);
        donanteActualizado.setId(donanteId);
        // La cuenta vinculada no se cambia desde una edición del perfil
        donanteActualizado.setUsuarioId(existente.getUsuarioId());
        PersonaDonante guardado = donanteRepository.save(donanteActualizado);
        observadoresRegistro.forEach(o -> o.donanteRegistrado(guardado));
        return mapToResponse(guardado);
    }

    @Override
    public List<DonanteResponse> buscar(String termino) {
        if (termino == null || termino.isBlank()) {
            return List.of();
        }
        String limpio = termino.trim();

        List<PersonaDonante> encontrados = limpio.contains("@")
                ? donanteRepository.findByContacto(TipoMedioDeContacto.EMAIL, limpio)
                // "30.111.222" o "20-30111222-3" -> solo dígitos, como se guardan en el CSV
                : donanteRepository.findByDocumento(limpio.replaceAll("[.\\-\\s]", ""));

        return encontrados.stream()
                .map(d -> getById(d.getId()))
                .toList();
    }

    @Override
    public void vincularCuenta(Long donanteId, UUID usuarioId) {
        PersonaDonante donante = getDonanteOrThrow(donanteId);
        if (usuarioId.equals(donante.getUsuarioId())) {
            return; // evento repetido
        }
        if (donante.getUsuarioId() != null) {
            log.warn("El donante {} ya tiene la cuenta {}; se ignora la cuenta {}", donanteId, donante.getUsuarioId(), usuarioId);
            return;
        }
        donante.setUsuarioId(usuarioId);
        donanteRepository.save(donante);
    }

    @Override
    public DonanteResponse crearEnDeposito(DatosRecibidosDonante donanteDto) {
        validateCreateRequest(donanteDto);
        if (donanteDto.usuarioId() != null) {
            throw new BusinessException("El alta en el depósito es para donantes sin cuenta: no lleva usuarioId.");
        }
        String email = emailDe(donanteDto.mediosDeContacto());
        if (email == null || email.isBlank()) {
            throw new BusinessException("El email es obligatorio: es el usuario con el que el donante va a ingresar.");
        }

        // Mismas validaciones que el alta normal (documento y email no repetidos) y mismos avisos de contactos
        DonanteResponse creado = create(donanteDto).perfil();

        // Mismo evento que la importación por CSV: auth crea la cuenta y notificaciones envía la bienvenida.
        // Sin importacionId, así no aplica el límite de envíos por archivo.
        PersonaDonante donante = getDonanteOrThrow(creado.id());
        observadoresSinCuenta.forEach(o -> o.donanteImportadoSinCuenta(donante, email, null));
        return creado;
    }

    /** Email de contacto del donante (el primero de tipo EMAIL), o null si no tiene. */
    private static String emailDe(PersonaDonante donante) {
        return emailDe(donante.getMediosDeContacto());
    }

    private static String emailDe(List<MedioDeContacto> medios) {
        return medios == null ? null : medios.stream()
                .filter(m -> m.getMedio() == TipoMedioDeContacto.EMAIL)
                .map(MedioDeContacto::getContacto)
                .findFirst()
                .orElse(null);
    }
}
