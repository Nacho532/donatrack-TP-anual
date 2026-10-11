package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.ddsi.incentivos.dtos.DonacionReponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.PerfilIncentivoDTO;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.services.IncentivosService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class IncentivosController {
    IncentivosService incentivosService;
    DonanteRepository donanteRepository;

    public IncentivosController(IncentivosService incentivosService, DonanteRepository donanteRepository) {
        this.incentivosService = incentivosService;
        this.donanteRepository = donanteRepository;
    }


    @PostMapping("incentives-service/donaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public void createDonation(@RequestBody CrearDonacionRequest crearDonacionRequest){
        incentivosService.agregarDonacion(crearDonacionRequest);
    }

    @GetMapping("incentives-service/donantes/{id}/insignias")
    public List<Insignia> getInsignias(@PathVariable Long id) {
        return incentivosService.buscarInsignias(id);
    }

    //Solo para testear es este
    @GetMapping("incentives-service/donantes/{id}")
    public Donante getDonante(@PathVariable Long id) {
        return donanteRepository.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Donante no encontrado"));
    }
    @GetMapping("incentives-service/donantes/{id}/perfil")
    public PerfilIncentivoDTO getPerfilDonante(@PathVariable Long id) {
        return incentivosService.obtenerPerfilParaFrontend(id);
    }
}
