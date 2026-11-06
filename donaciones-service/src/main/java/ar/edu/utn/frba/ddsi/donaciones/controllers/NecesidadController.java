package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.security.TokenInterceptor;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.dto.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donaciones-service/entidades-beneficiarias/{entidadId}/necesidades")
public class NecesidadController {

    private final NecesidadService service;

    public NecesidadController(NecesidadService service) {
        this.service = service;
    }

    @GetMapping
    public List<NecesidadResponse> getByEntidad(@PathVariable Long entidadId) {
        return service.getByEntidadId(entidadId);
    }

    @GetMapping("/{necesidadId}")
    public NecesidadResponse getById(@PathVariable Long entidadId, @PathVariable Long necesidadId) {
        return service.getById(entidadId, necesidadId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NecesidadResponse create(@PathVariable Long entidadId, @RequestBody DatosRecibidosNecesidad datos,
                                    @RequestAttribute(name = TokenInterceptor.USUARIO_ID, required = false) String usuarioId,
                                    @RequestAttribute(name = TokenInterceptor.ROL, required = false) String rol) {
        service.verificarAcceso(entidadId, usuarioId, rol);
        return service.create(entidadId, datos);
    }

    @PutMapping("/{necesidadId}")
    public NecesidadResponse update(@PathVariable Long entidadId, @PathVariable Long necesidadId,
                                    @RequestBody DatosRecibidosNecesidad datos,
                                    @RequestAttribute(name = TokenInterceptor.USUARIO_ID, required = false) String usuarioId,
                                    @RequestAttribute(name = TokenInterceptor.ROL, required = false) String rol) {
        service.verificarAcceso(entidadId, usuarioId, rol);
        return service.update(entidadId, necesidadId, datos);
    }

    @DeleteMapping("/{necesidadId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long entidadId, @PathVariable Long necesidadId,
                       @RequestAttribute(name = TokenInterceptor.USUARIO_ID, required = false) String usuarioId,
                       @RequestAttribute(name = TokenInterceptor.ROL, required = false) String rol) {
        service.verificarAcceso(entidadId, usuarioId, rol);
        service.deleteById(entidadId, necesidadId);
    }
}
