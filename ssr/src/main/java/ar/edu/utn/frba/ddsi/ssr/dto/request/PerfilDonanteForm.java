package ar.edu.utn.frba.ddsi.ssr.dto.request;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.Genero;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.TipoEntidad;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.ssr.dto.response.PerfilDonante;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.BindingResult;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mi perfil (P18): lo que el donante puede cambiar. Los campos obligatorios dependen del tipo de persona, así que
 * esas reglas se validan en {@link #validar(boolean, BindingResult)}; las de formato, con anotaciones.
 */
@Getter
@Setter
public class PerfilDonanteForm {

    /** Filas de representantes que se muestran (las vacías se ignoran). */
    public static final int FILAS_REPRESENTANTES = 4;

    private static final String TELEFONO = "^$|^[0-9+()\\s-]{8,20}$";
    private static final String MENSAJE_TELEFONO = "Ingresá solo números, por ejemplo: 11 4567-8901.";

    @Size(max = 100, message = "Usá hasta 100 caracteres.")
    private String nombre;

    @Size(max = 100, message = "Usá hasta 100 caracteres.")
    private String apellido;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaDeNacimiento;

    private Genero genero;

    @Size(max = 100, message = "Usá hasta 100 caracteres.")
    private String direccion;

    @Size(max = 100, message = "Usá hasta 100 caracteres.")
    private String razonSocial;

    private TipoEntidad tipoEntidad;

    @Size(max = 100, message = "Usá hasta 100 caracteres.")
    private String rubro;

    @Pattern(regexp = TELEFONO, message = MENSAJE_TELEFONO)
    private String telefono;

    @Pattern(regexp = TELEFONO, message = MENSAJE_TELEFONO)
    private String whatsapp;

    private TipoMedioDeContacto medioPredeterminado = TipoMedioDeContacto.EMAIL;

    private List<RepresentanteForm> representantes = new ArrayList<>();

    /** El formulario con los datos actuales. */
    public static PerfilDonanteForm desde(PerfilDonante p) {
        PerfilDonanteForm f = new PerfilDonanteForm();
        f.nombre = p.nombre();
        f.apellido = p.apellido();
        f.fechaDeNacimiento = p.fechaDeNacimiento();
        f.genero = enumDe(Genero.class, p.genero());
        f.direccion = p.direccion();
        f.razonSocial = p.razonSocial();
        f.tipoEntidad = enumDe(TipoEntidad.class, p.tipoEntidad());
        f.rubro = p.rubro();
        f.telefono = p.telefono();
        f.whatsapp = p.whatsapp();
        TipoMedioDeContacto medio = enumDe(TipoMedioDeContacto.class, p.medioPredeterminado());
        f.medioPredeterminado = medio == null ? TipoMedioDeContacto.EMAIL : medio;
        p.representantesOVacio().forEach(r -> f.representantes.add(new RepresentanteForm(r.nombre(), r.correoElectronico())));
        f.completarFilas();
        return f;
    }

    /** Deja al menos {@value #FILAS_REPRESENTANTES} filas para agregar representantes sin JavaScript. */
    public void completarFilas() {
        while (representantes.size() < FILAS_REPRESENTANTES) {
            representantes.add(new RepresentanteForm());
        }
    }

    /** Reglas que dependen del tipo de persona y del medio elegido. */
    public void validar(boolean esPersona, BindingResult validacion) {
        requerido(direccion, "direccion", "Ingresá la dirección.", validacion);
        if (esPersona) {
            requerido(nombre, "nombre", "Ingresá tu nombre.", validacion);
            requerido(apellido, "apellido", "Ingresá tu apellido.", validacion);
            if (fechaDeNacimiento == null || !fechaDeNacimiento.isBefore(LocalDate.now())) {
                validacion.rejectValue("fechaDeNacimiento", "fecha", "Ingresá una fecha de nacimiento anterior a hoy.");
            }
            if (genero == null) validacion.rejectValue("genero", "genero", "Elegí una opción.");
        } else {
            requerido(razonSocial, "razonSocial", "Ingresá la razón social.", validacion);
            requerido(rubro, "rubro", "Ingresá el rubro.", validacion);
            if (tipoEntidad == null) validacion.rejectValue("tipoEntidad", "tipo", "Elegí el tipo de organización.");
            List<RepresentanteForm> cargados = representantes.stream().filter(r -> !r.estaVacio()).toList();
            if (cargados.isEmpty()) {
                validacion.rejectValue("representantes", "representantes", "Indicá al menos un representante.");
            }
            for (int i = 0; i < representantes.size(); i++) {
                RepresentanteForm r = representantes.get(i);
                if (r.estaVacio()) continue;
                if (r.getNombre() == null || r.getNombre().isBlank()) {
                    validacion.rejectValue("representantes[" + i + "].nombre", "nombre", "Ingresá el nombre.");
                }
                if (r.getCorreoElectronico() == null || !r.getCorreoElectronico().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                    validacion.rejectValue("representantes[" + i + "].correoElectronico", "email", "Ingresá un email válido.");
                }
            }
        }
        if (medioPredeterminado == TipoMedioDeContacto.TELEFONO && vacio(telefono)) {
            validacion.rejectValue("telefono", "preferido", "Completá el teléfono: lo elegiste como medio preferido.");
        }
        if (medioPredeterminado == TipoMedioDeContacto.WHATSAPP && vacio(whatsapp)) {
            validacion.rejectValue("whatsapp", "preferido", "Completá el WhatsApp: lo elegiste como medio preferido.");
        }
    }

    /** Cuerpo de PUT /donantes/mi-perfil. */
    public Map<String, Object> aRequest(boolean esPersona) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("direccion", direccion.trim());
        if (esPersona) {
            cuerpo.put("nombre", nombre.trim());
            cuerpo.put("apellido", apellido.trim());
            cuerpo.put("fechaDeNacimiento", fechaDeNacimiento.toString());
            cuerpo.put("genero", genero.name());
        } else {
            cuerpo.put("razonSocial", razonSocial.trim());
            cuerpo.put("tipoEntidad", tipoEntidad.name());
            cuerpo.put("rubro", rubro.trim());
            cuerpo.put("representantes", representantes.stream().filter(r -> !r.estaVacio()).map(RepresentanteForm::aRequest).toList());
        }
        cuerpo.put("telefono", vacio(telefono) ? null : telefono.trim());
        cuerpo.put("whatsapp", vacio(whatsapp) ? null : whatsapp.trim());
        cuerpo.put("medioPredeterminado", medioPredeterminado == null ? TipoMedioDeContacto.EMAIL.name() : medioPredeterminado.name());
        return cuerpo;
    }

    private static void requerido(String valor, String campo, String mensaje, BindingResult validacion) {
        if (vacio(valor)) validacion.rejectValue(campo, "requerido", mensaje);
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private static <E extends Enum<E>> E enumDe(Class<E> tipo, String valor) {
        try {
            return valor == null ? null : Enum.valueOf(tipo, valor);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
