package ar.edu.utn.frba.ddsi.ssr.dto.request;

import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.validation.BindingResult;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Mi perfil de la entidad beneficiaria (P18): datos y representantes (a sus emails llegan los avisos). */
@Getter
@Setter
public class PerfilEntidadForm {

    /** Filas de representantes que se muestran (las vacías se ignoran). */
    public static final int FILAS_REPRESENTANTES = 4;

    @NotBlank(message = "Ingresá la razón social.")
    @Size(max = 255, message = "Usá hasta 255 caracteres.")
    private String razonSocial;

    @NotBlank(message = "Ingresá la dirección.")
    @Size(max = 255, message = "Usá hasta 255 caracteres.")
    private String direccion;

    @NotBlank(message = "Ingresá un teléfono.")
    @Pattern(regexp = "^$|^[0-9+()\\s-]{8,20}$", message = "Ingresá solo números, por ejemplo: 11 4567-8901.")
    private String telefono;

    private List<RepresentanteForm> representantes = new ArrayList<>();

    public static PerfilEntidadForm desde(EntidadRespuesta e) {
        PerfilEntidadForm f = new PerfilEntidadForm();
        f.razonSocial = e.razonSocial();
        f.direccion = e.direccion();
        f.telefono = e.telefono();
        e.representantesOVacio().forEach(r -> f.representantes.add(new RepresentanteForm(r.nombre(), r.correoElectronico())));
        f.completarFilas();
        return f;
    }

    /** Deja al menos {@value #FILAS_REPRESENTANTES} filas para agregar representantes sin JavaScript. */
    public void completarFilas() {
        while (representantes.size() < FILAS_REPRESENTANTES) {
            representantes.add(new RepresentanteForm());
        }
    }

    /** Al menos un representante, y cada fila cargada con nombre y email válido. */
    public void validar(BindingResult validacion) {
        if (representantes.stream().allMatch(RepresentanteForm::estaVacio)) {
            validacion.rejectValue("representantes", "representantes", "Indicá al menos un representante.");
        }
        for (int i = 0; i < representantes.size(); i++) {
            RepresentanteForm r = representantes.get(i);
            if (r.estaVacio()) continue;
            if (r.getNombre() == null || r.getNombre().isBlank()) {
                validacion.rejectValue("representantes[" + i + "].nombre", "nombre", "Ingresá el nombre.");
            }
            if (r.getCorreoElectronico() == null || !r.getCorreoElectronico().trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                validacion.rejectValue("representantes[" + i + "].correoElectronico", "email", "Ingresá un email válido.");
            }
        }
    }

    /** Cuerpo de PUT /entidades-beneficiarias/mi-entidad. */
    public Map<String, Object> aRequest() {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("razonSocial", razonSocial.trim());
        cuerpo.put("direccion", direccion.trim());
        cuerpo.put("telefono", telefono.trim());
        cuerpo.put("representantes", representantes.stream().filter(r -> !r.estaVacio()).map(RepresentanteForm::aRequest).toList());
        return cuerpo;
    }
}
