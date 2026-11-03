package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.EntidadesClient;
import ar.edu.utn.frba.ddsi.ssr.clients.IncentivosClient;
import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonanteDestacado;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaDestacada;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaPublica;
import ar.edu.utn.frba.ddsi.ssr.dto.response.PosicionRanking;
import ar.edu.utn.frba.ddsi.ssr.dto.response.RankingMensual;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Páginas públicas, accesibles sin iniciar sesión (Controlador en MVC). */
@Controller
public class PublicoController {

    private static final ZoneId ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final Locale ES = Locale.forLanguageTag("es-AR");
    /** Destacados de la portada: entregas de los últimos 30 días, hasta 6. */
    private static final int DIAS_DESTACADOS = 30;
    private static final int MAX_DESTACADOS = 6;

    /** Email de contacto de la organización; se configura por entorno (SSR_CONTACTO_EMAIL). */
    private final String contactoEmail;
    private final LogisticaClient logisticaClient;
    private final EntidadesClient entidadesClient;
    private final IncentivosClient incentivosClient;

    public PublicoController(@Value("${ssr.legal.contacto-email}") String contactoEmail,
                             LogisticaClient logisticaClient, EntidadesClient entidadesClient,
                             IncentivosClient incentivosClient) {
        this.contactoEmail = contactoEmail;
        this.logisticaClient = logisticaClient;
        this.entidadesClient = entidadesClient;
        this.incentivosClient = incentivosClient;
    }

    /**
     * Portada (P01, req. UI 1): propósito, donaciones destacadas del último mes, los tres primeros del ranking mensual
     * y los accesos a fotos, registro/ingreso e información legal. Cada sección con datos se pide por separado: si
     * un servicio no responde, esa sección no se muestra y la portada igual carga.
     */
    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("destacados", destacadosDelMes());
        incentivosClient.destacados().ifPresent(ranking -> {
            model.addAttribute("podio", podio(ranking));
            model.addAttribute("mesRanking", nombreDelMes(ranking));
        });
        return "publico/index";
    }

    /** Información legal, privacidad y accesibilidad (P04, req. UI 1.iii). Página estática, no consume servicios. */
    @GetMapping("/legal")
    public String legal(Model model) {
        model.addAttribute("contactoEmail", contactoEmail);
        return "publico/legal";
    }

    // ------------------------------------------------------------------ auxiliares de la portada

    /** Las entregas más recientes de los últimos 30 días; primero las que tienen foto. Sin datos de donantes. */
    private List<EntregaDestacada> destacadosDelMes() {
        try {
            List<EntregaPublica> entregas = logisticaClient.listarEntregasRealizadas(false,
                    LocalDate.now(ARGENTINA).minusDays(DIAS_DESTACADOS), 50);
            Map<Long, String> entidades = nombresDeEntidades();
            List<EntregaPublica> conFoto = entregas.stream().filter(e -> !e.fotosVisibles().isEmpty()).toList();
            List<EntregaPublica> sinFoto = entregas.stream().filter(e -> e.fotosVisibles().isEmpty()).toList();
            List<EntregaPublica> elegidas = new ArrayList<>(conFoto);
            elegidas.addAll(sinFoto);
            return elegidas.stream().limit(MAX_DESTACADOS)
                    .map(e -> new EntregaDestacada(e.subcategoria(), e.cantidadTexto(),
                            entidades.getOrDefault(e.entidadBeneficiariaId(), "una entidad beneficiaria"),
                            e.fechaEntrega(),
                            e.fotosVisibles().isEmpty() ? null : e.fotosVisibles().getFirst().rutaArchivo()))
                    .toList();
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            return List.of();
        }
    }

    private Map<Long, String> nombresDeEntidades() {
        try {
            return entidadesClient.listarEntidades().stream()
                    .collect(Collectors.toMap(EntidadRespuesta::id, EntidadRespuesta::razonSocial, (a, b) -> a));
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            return Map.of();
        }
    }

    /** Los tres primeros con su categoría (la categoría es pública junto al nombre; si no responde, se omite). */
    private List<DonanteDestacado> podio(RankingMensual ranking) {
        List<DonanteDestacado> podio = new ArrayList<>();
        for (PosicionRanking p : ranking.podio()) {
            String categoria = Optional.ofNullable(p.donanteId()).flatMap(incentivosClient::categoriaDe).orElse(null);
            podio.add(new DonanteDestacado(p.posicion(), p.nombre(), categoria, p.misionesCumplidas()));
        }
        return podio;
    }

    /** "octubre de 2026". */
    private static String nombreDelMes(RankingMensual ranking) {
        return Month.of(ranking.mes()).getDisplayName(TextStyle.FULL_STANDALONE, ES) + " de " + ranking.anio();
    }
}
