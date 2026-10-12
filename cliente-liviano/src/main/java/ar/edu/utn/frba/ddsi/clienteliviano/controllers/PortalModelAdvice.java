package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.DonanteDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.Rol;
import ar.edu.utn.frba.ddsi.clienteliviano.services.DonanteClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.EntidadClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.SesionUsuarioService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.client.RestClientException;

@ControllerAdvice(assignableTypes = {DonanteController.class, EntidadController.class, LogisticaController.class})
public class PortalModelAdvice {

    private final SesionUsuarioService sesionUsuarioService;
    private final DonanteClientService donanteClientService;
    private final EntidadClientService entidadClientService;

    public PortalModelAdvice(SesionUsuarioService sesionUsuarioService,
                             DonanteClientService donanteClientService,
                             EntidadClientService entidadClientService) {
        this.sesionUsuarioService = sesionUsuarioService;
        this.donanteClientService = donanteClientService;
        this.entidadClientService = entidadClientService;
    }

    @ModelAttribute("donanteActual")
    public DonanteDTO donanteActual() {
        if (sesionUsuarioService.rol() != Rol.DONANTE) {
            return null;
        }
        Long id = sesionUsuarioService.usuarioId();
        if (id == null) {
            return null;
        }
        try {
            return donanteClientService.obtener(id);
        } catch (RestClientException e) {
            return null;
        }
    }

    @ModelAttribute("entidadActual")
    public EntidadBeneficiariaDTO entidadActual() {
        if (sesionUsuarioService.rol() != Rol.ENTIDAD) {
            return null;
        }
        Long id = sesionUsuarioService.usuarioId();
        if (id == null) {
            return null;
        }
        try {
            return entidadClientService.obtenerEntidad(id);
        } catch (RestClientException e) {
            return null;
        }
    }
}
