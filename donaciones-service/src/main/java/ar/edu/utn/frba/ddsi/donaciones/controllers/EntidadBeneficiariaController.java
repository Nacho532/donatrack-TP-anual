package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosEntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.dto.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAlta;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donaciones-service/entidades-beneficiarias")
public class EntidadBeneficiariaController {

    private final EntidadBeneficiariaService service;

    public EntidadBeneficiariaController(EntidadBeneficiariaService service) {
        this.service = service;
    }

    @GetMapping
    public List<EntidadBeneficiariaResponse> getAll() {
        return service.getAll();
    }

    /** Listado para donantes (P13): datos públicos y necesidades abiertas; ?q= filtra por razón social. */
    @GetMapping("/resumen")
    public List<ar.edu.utn.frba.ddsi.donaciones.dto.EntidadResumenResponse> resumen(@RequestParam(name = "q", required = false) String q) {
        return service.resumen(q);
    }

    /**
     * La entidad de quien inició sesión (rol ENTIDAD). El usuario sale del token (claim sub, que deja
     * TokenInterceptor en la request), no de la URL: nadie puede pedir la entidad de otra cuenta.
     */
    @GetMapping("/mi-entidad")
    public EntidadBeneficiariaResponse miEntidad(
            @RequestAttribute(ar.edu.utn.frba.ddsi.donaciones.security.TokenInterceptor.USUARIO_ID) String usuarioId) {
        return service.getByUsuarioId(java.util.UUID.fromString(usuarioId));
    }

    /** Mi perfil (P18): la entidad de la cuenta cambia sus datos y representantes (la ubicación no). */
    @PutMapping("/mi-entidad")
    public EntidadBeneficiariaResponse actualizarMiEntidad(
            @RequestAttribute(ar.edu.utn.frba.ddsi.donaciones.security.TokenInterceptor.USUARIO_ID) String usuarioId,
            @RequestBody ar.edu.utn.frba.ddsi.donaciones.dto.ActualizarPerfilEntidadRequest datos) {
        return service.actualizarPropia(java.util.UUID.fromString(usuarioId), datos);
    }

    @GetMapping("/{id}")
    public EntidadBeneficiariaResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    /** 201 si se creó la entidad; 200 si la cuenta (usuarioId) ya tenía perfil. */
    @PostMapping
    public ResponseEntity<EntidadBeneficiariaResponse> create(@RequestBody DatosRecibidosEntidadBeneficiaria datos) {
        ResultadoAlta<EntidadBeneficiariaResponse> resultado = service.create(datos);
        return ResponseEntity.status(resultado.creado() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(resultado.perfil());
    }

    @PutMapping("/{id}")
    public EntidadBeneficiariaResponse update(@PathVariable Long id, @RequestBody DatosRecibidosEntidadBeneficiaria datos) {
        return service.update(id, datos);
    }

    /**
     * Baja de la entidad (solo ADMIN). 200 con el id de su cuenta, para quitarle también el acceso;
     * 409 si tiene donaciones asignadas; 404 si no existe.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.deleteById(id));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
}
