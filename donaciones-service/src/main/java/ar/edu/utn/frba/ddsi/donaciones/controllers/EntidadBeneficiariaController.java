package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosEntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.dto.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import org.springframework.http.HttpStatus;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntidadBeneficiariaResponse create(@RequestBody DatosRecibidosEntidadBeneficiaria datos) {
        return service.create(datos);
    }

    @PutMapping("/{id}")
    public EntidadBeneficiariaResponse update(@PathVariable Long id, @RequestBody DatosRecibidosEntidadBeneficiaria datos) {
        return service.update(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteById(id);
    }
}
