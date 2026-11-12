package ar.edu.utn.frba.ddsi.donaciones.graphql;

import ar.edu.utn.frba.ddsi.donaciones.dto.DonacionResumidaDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Consultas GraphQL de donaciones (E6, req. 5): filtros dinámicos y selección de campos sobre el mismo caso de uso que
 * GET /donaciones (DonacionService.buscar con la Specification de filtros). Reusa el DTO del REST: GraphQL solo arma la
 * respuesta con los campos pedidos. Solo lectura: las altas y cambios siguen por REST, donde están las reglas de negocio.
 */
@Controller
public class DonacionesGraphqlController {

    private static final int TAMANIO_MAXIMO = 200;

    private final DonacionService donacionService;

    public DonacionesGraphqlController(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    @QueryMapping
    @Transactional(readOnly = true)
    public List<DonacionResumidaDTO> donaciones(@Argument FiltroDonaciones filtro, @Argument Integer pagina,
                                                @Argument Integer tamanio) {
        FiltroDonaciones f = filtro == null ? new FiltroDonaciones(null, null, null, null, null, null, null) : filtro;
        LocalDateTime desde = f.registradaDesde() == null ? null : LocalDate.parse(f.registradaDesde()).atStartOfDay();
        LocalDateTime hasta = f.registradaHasta() == null ? null : LocalDate.parse(f.registradaHasta()).plusDays(1).atStartOfDay();
        int tam = Math.clamp(tamanio == null ? 50 : tamanio, 1, TAMANIO_MAXIMO);
        int pag = Math.max(pagina == null ? 0 : pagina, 0);
        return donacionService.buscar(f.donanteId(), f.entidadId(), f.estados(), f.categoriaId(), f.subcategoriaIds()).stream()
                .filter(d -> desde == null || (d.fechaRegistro() != null && !d.fechaRegistro().isBefore(desde)))
                .filter(d -> hasta == null || (d.fechaRegistro() != null && d.fechaRegistro().isBefore(hasta)))
                .skip((long) pag * tam)
                .limit(tam)
                .toList();
    }

    @QueryMapping
    @Transactional(readOnly = true)
    public DonacionResumidaDTO donacion(@Argument Long id) {
        try {
            return donacionService.obtenerPorId(id);
        } catch (ResourceNotFoundException e) {
            return null;
        }
    }

    /** Una fecha mal escrita es un error del pedido (BAD_REQUEST en "errors"), no un error interno. */
    @GraphQlExceptionHandler
    public GraphQLError fechaInvalida(DateTimeParseException e, DataFetchingEnvironment entorno) {
        return GraphqlErrorBuilder.newError(entorno)
                .errorType(ErrorType.BAD_REQUEST)
                .message("Fecha inválida: usá el formato AAAA-MM-DD.")
                .build();
    }
}
