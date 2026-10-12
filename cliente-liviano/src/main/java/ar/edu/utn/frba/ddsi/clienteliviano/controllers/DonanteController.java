package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.DonanteDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.FiltroEstadoDonacion;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.NecesidadDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.services.DonacionClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.DonanteClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.EntidadClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.IncentivosClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.SesionUsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;

import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/donante")
public class DonanteController {

    private final DonacionClientService donacionClientService;
    private final EntidadClientService entidadClientService;
    private final IncentivosClientService incentivosClientService;
    private final DonanteClientService donanteClientService;
    private final SesionUsuarioService sesionUsuarioService;

    public DonanteController(DonacionClientService donacionClientService,
                             EntidadClientService entidadClientService,
                             IncentivosClientService incentivosClientService,
                             DonanteClientService donanteClientService,
                             SesionUsuarioService sesionUsuarioService) {
        this.donacionClientService = donacionClientService;
        this.entidadClientService = entidadClientService;
        this.incentivosClientService = incentivosClientService;
        this.donanteClientService = donanteClientService;
        this.sesionUsuarioService = sesionUsuarioService;
    }

    @GetMapping("/mis-donaciones")
    public String listarDonaciones(@RequestParam(required = false) String estado,
                                   @RequestParam(required = false) Long categoria,
                                   @RequestParam(name = "subcategoria", required = false) List<Long> subcategorias,
                                   Model model) {
        FiltroEstadoDonacion filtro = FiltroEstadoDonacion.desde(estado);

        model.addAttribute("filtros", FiltroEstadoDonacion.values());
        model.addAttribute("filtroElegido", filtro);
        model.addAttribute("categorias", entidadClientService.obtenerCategoriasConSubcategorias());
        model.addAttribute("categoriaElegida", categoria);
        model.addAttribute("subcategoriasElegidas", subcategorias != null ? subcategorias : List.of());

        try {
            model.addAttribute("donaciones",
                    donacionClientService.buscarDeDonante(sesionUsuarioService.usuarioId(), filtro.getEstados(), categoria, subcategorias));
        } catch (RestClientException e) {
            System.err.println("Error al obtener las donaciones del donante: " + e.getMessage());
            model.addAttribute("donaciones", List.of());
            model.addAttribute("mensajeError", "No se pudieron cargar tus donaciones. Intentá nuevamente más tarde.");
        }
        return "donante/donaciones";
    }

    @GetMapping("/entidades")
    public String listarEntidades(Model model) {
        model.addAttribute("entidades", entidadClientService.obtenerTodasLasEntidades());
        return "donante/entidades";
    }

    @GetMapping("/incentivos")
    public String verIncentivos(Model model) {
        // Los incentivos son solo para personas humanas
        DonanteDTO donante = obtenerDonanteActual();
        if (donante != null && "JURIDICA".equals(donante.tipoPersona())) {
            model.addAttribute("esJuridica", true);
            return "donante/incentivos";
        }
        model.addAttribute("perfil", incentivosClientService.obtenerPerfil(sesionUsuarioService.usuarioId()));
        return "donante/incentivos";
    }

    private DonanteDTO obtenerDonanteActual() {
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

    @GetMapping("/entidades/{id}/necesidades")
    public String necesidadesDeEntidad(@PathVariable Long id, Model model) {
        EntidadBeneficiariaDTO entidad = entidadClientService.obtenerEntidad(id);
        if (entidad == null) {
            model.addAttribute("mensajeError", "La entidad no existe o no se pudo cargar.");
            return "donante/entidad-necesidades";
        }
        model.addAttribute("entidad", entidad);

        List<NecesidadDTO> necesidades = entidadClientService.obtenerNecesidades(id);
        if (necesidades == null) {
            model.addAttribute("mensajeError", "No se pudieron cargar las necesidades de esta entidad.");
        } else {
            model.addAttribute("necesidades", necesidades.stream()
                    .sorted(Comparator.comparing(NecesidadDTO::cubierta)
                            .thenComparing(NecesidadDTO::fechaCreacion, Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList());
        }
        return "donante/entidad-necesidades";
    }
}
