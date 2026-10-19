package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.AdministradorResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosAdministrador;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaAdministradoraService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donaciones-service/administradores")
public class AdministradoresController {

    private final PersonaAdministradoraService administradoraService;

    public AdministradoresController(PersonaAdministradoraService administradoraService) {
        this.administradoraService = administradoraService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdministradorResponse registrar(@RequestBody DatosRecibidosAdministrador datos) {
        return administradoraService.create(datos);
    }

    @GetMapping
    public List<AdministradorResponse> obtenerTodos() {
        return administradoraService.getAll();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        administradoraService.deleteById(id);
    }
}
