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
