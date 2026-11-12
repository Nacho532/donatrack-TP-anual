package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonante;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.ImportacionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAlta;
import ar.edu.utn.frba.ddsi.donaciones.security.TokenInterceptor;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteImportService;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteService;
import ar.edu.utn.frba.ddsi.donaciones.services.VerificacionVinculoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/donaciones-service/donantes")
public class DonantesController {

    // Crear interface de DonanteService, crear en services
    private final DonanteService donantesService;
    private final DonanteImportService donanteImportService;
    private final VerificacionVinculoService verificacionVinculo;
    private final ar.edu.utn.frba.ddsi.donaciones.services.ImportacionEnSegundoPlano importacionEnSegundoPlano;

    public DonantesController(
            DonanteService donantesService,
            DonanteImportService donanteImportService,
            VerificacionVinculoService verificacionVinculo,
            ar.edu.utn.frba.ddsi.donaciones.services.ImportacionEnSegundoPlano importacionEnSegundoPlano
    ) {
        this.donantesService = donantesService;
        this.donanteImportService = donanteImportService;
        this.verificacionVinculo = verificacionVinculo;
        this.importacionEnSegundoPlano = importacionEnSegundoPlano;
    }

    @GetMapping("/{id}")
    // DonanteResponse va a representar un DTO
    // mouse en DonanteResponse -> more actions -> create record -> mover al package dto
    public DonanteResponse getById(@PathVariable Long id,
                                   @RequestAttribute(name = TokenInterceptor.USUARIO_ID, required = false) String usuarioId,
                                   @RequestAttribute(name = TokenInterceptor.ROL, required = false) String rol) {
        return this.donantesService.getById(donantesService.donanteVisible(id, usuarioId, rol));
    }

    /** Mi perfil (P18): todos los datos del donante de la cuenta, para editarlos. */
    @GetMapping("/mi-perfil/datos")
    public ar.edu.utn.frba.ddsi.donaciones.dto.DonantePerfilResponse miPerfilDatos(
            @RequestAttribute(TokenInterceptor.USUARIO_ID) String usuarioId) {
        return donantesService.perfilPropio(UUID.fromString(usuarioId));
    }

    /** Mi perfil (P18): el donante cambia sus datos; el documento, el tipo y el email de la cuenta no cambian. */
    @PutMapping("/mi-perfil")
    public ar.edu.utn.frba.ddsi.donaciones.dto.DonantePerfilResponse actualizarMiPerfil(
            @RequestAttribute(TokenInterceptor.USUARIO_ID) String usuarioId,
            @RequestBody ar.edu.utn.frba.ddsi.donaciones.dto.ActualizarPerfilDonanteRequest datos) {
        return donantesService.actualizarPerfilPropio(UUID.fromString(usuarioId), datos);
    }

    /** El donante de la cuenta del token (panel del donante, P10): sin recibir ids. */
    @GetMapping("/mi-perfil")
    public DonanteResponse miPerfil(@RequestAttribute(TokenInterceptor.USUARIO_ID) String usuarioId) {
        return donantesService.getByUsuarioId(UUID.fromString(usuarioId));
    }

    /**
     * 201 si se creó el perfil; 200 si la cuenta ya tenía perfil; 202 si hay un perfil sin cuenta con el mismo documento
     * y email: se envió un código al email y la cuenta se vincula al confirmarlo (POST /mi-perfil/verificacion).
     */
    @PostMapping
    public ResponseEntity<DonanteResponse> registrarDonante(@RequestBody DatosRecibidosDonante donante){
        ResultadoAlta<DonanteResponse> resultado = donantesService.create(donante);
        HttpStatus estado = resultado.pendienteVerificacion() ? HttpStatus.ACCEPTED
                : resultado.creado() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(estado).body(resultado.perfil());
    }

    /** Confirma el email con el código y vincula la cuenta del token con el perfil existente (F21). Solo DONANTE. */
    @PostMapping("/mi-perfil/verificacion")
    public DonanteResponse verificarVinculo(@RequestAttribute(TokenInterceptor.USUARIO_ID) String usuarioId,
                                            @RequestBody java.util.Map<String, String> cuerpo) {
        return donantesService.getById(verificacionVinculo.verificar(UUID.fromString(usuarioId), cuerpo.get("codigo")));
    }

    /** Manda un código nuevo (el anterior deja de valer). Solo DONANTE. */
    @PostMapping("/mi-perfil/verificacion/reenviar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reenviarCodigo(@RequestAttribute(TokenInterceptor.USUARIO_ID) String usuarioId) {
        verificacionVinculo.reenviar(UUID.fromString(usuarioId));
    }

    /**
     * Alta en el depósito, solo ADMIN (TokenInterceptor). Se separa de POST /donantes, que es público
     * (registro): si ese endpoint creara cuentas, cualquiera podría generar cuentas y emails para direcciones ajenas.
     */
    @PostMapping("/deposito")
    @ResponseStatus(HttpStatus.CREATED)
    public DonanteResponse registrarEnDeposito(@RequestBody DatosRecibidosDonante donante) {
        return donantesService.crearEnDeposito(donante);
    }

    @PutMapping("/{id}")
    public DonanteResponse actualizarDonante(@PathVariable Long id, @RequestBody DatosRecibidosDonante donanteDto) {
        return this.donantesService.update(id, donanteDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        donantesService.deleteById(id);
    }

    /**
     * Importación por CSV. Con segundoPlano=true responde enseguida 202 con el id y el archivo se procesa aparte (F06):
     * el estado se consulta en GET /importaciones/{id}. Sin el parámetro, espera y devuelve el resumen (200).
     */
    @PostMapping("/importaciones")
    public ResponseEntity<?> importarMasiva(@RequestParam("file") MultipartFile file,
                                            @RequestParam(name = "segundoPlano", defaultValue = "false") boolean segundoPlano) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        if (segundoPlano) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(importacionEnSegundoPlano.iniciar(file));
        }
        ImportacionDonantesResponse reporte = this.donanteImportService.importarDonantes(file);
        return ResponseEntity.ok(reporte);
    }

    /** Cómo va una importación en segundo plano (ADMIN). 404 si no existe o es muy vieja. */
    @GetMapping("/importaciones/{id}")
    public ResponseEntity<ar.edu.utn.frba.ddsi.donaciones.dto.ImportacionEstadoResponse> estadoImportacion(@PathVariable UUID id) {
        return ResponseEntity.of(importacionEnSegundoPlano.estado(id));
    }
    @GetMapping("/buscar")
    public List<DonanteResponse> buscar(@RequestParam("q") String termino) {
        return donantesService.buscar(termino);
    }

}
