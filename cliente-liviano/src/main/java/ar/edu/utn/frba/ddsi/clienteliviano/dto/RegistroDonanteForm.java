package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter
public class RegistroDonanteForm {

    private String tipoPersona = "HUMANA";

    // Persona humana
    private String nombre;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaDeNacimiento;
    private String genero;
    private String tipoDocumento = "DNI";

    // Persona jurídica
    private String razonSocial;
    private String tipoEntidad;
    private String rubro;
    private String representanteNombre;

    // Comunes
    private String documento;
    private String direccion;
    private String email;
    private String telefono;
    private String whatsapp;
    private String medioPredeterminado = "EMAIL";
    private String password;
    private String confirmarPassword;

    public boolean esHumana() {
        return "HUMANA".equals(tipoPersona);
    }

    public String validar() {
        String error = validarDatos();
        return error != null ? error : validarPassword(password, confirmarPassword);
    }


    // Devuelve el primer error encontrado, o null si el formulario es válido
    public String validarDatos() {
        if (!"HUMANA".equals(tipoPersona) && !"JURIDICA".equals(tipoPersona)) {
            return "Elegí si te registrás como persona humana o jurídica.";
        }
        if (esHumana()) {
            if (vacio(nombre) || fechaDeNacimiento == null || vacio(genero) || vacio(tipoDocumento)) {
                return "Completá nombre, fecha de nacimiento, género y tipo de documento.";
            }
            if (!fechaDeNacimiento.isBefore(LocalDate.now())) {
                return "La fecha de nacimiento tiene que ser anterior a hoy.";
            }
        } else if (vacio(razonSocial) || vacio(tipoEntidad) || vacio(rubro) || vacio(representanteNombre)) {
            return "Completá razón social, tipo, rubro y el nombre del representante.";
        }
        if (vacio(documento) || vacio(direccion)) {
            return "Completá el documento y la dirección.";
        }
        if (vacio(email) || !email.contains("@")) {
            return "Ingresá un correo electrónico válido.";
        }
        if ("TELEFONO".equals(medioPredeterminado) && vacio(telefono)
                || "WHATSAPP".equals(medioPredeterminado) && vacio(whatsapp)) {
            return "Cargá el medio de contacto que elegiste como predeterminado.";
        }
        return null;
    }

    public RegistroDonanteRequest toRequest() {
        List<MedioDeContactoDTO> medios = new ArrayList<>();
        medios.add(new MedioDeContactoDTO("EMAIL", email.trim()));
        if (!vacio(telefono)) medios.add(new MedioDeContactoDTO("TELEFONO", telefono.trim()));
        if (!vacio(whatsapp)) medios.add(new MedioDeContactoDTO("WHATSAPP", whatsapp.trim()));

        MedioDeContactoDTO predeterminado = medios.stream()
                .filter(m -> m.medio().equals(medioPredeterminado))
                .findFirst()
                .orElse(medios.getFirst());

        boolean humana = esHumana();
        return new RegistroDonanteRequest(
                humana ? nombre.trim() : null,
                humana ? fechaDeNacimiento : null,
                documento.replaceAll("[.\\-\\s]", ""),
                direccion.trim(),
                humana ? tipoDocumento : "CUIT",
                humana ? genero : null,
                humana ? null : razonSocial.trim(),
                tipoPersona,
                humana ? null : rubro.trim(),
                medios,
                predeterminado,
                humana ? List.of() : List.of(new RepresentanteDTO(representanteNombre.trim(), email.trim())),
                humana ? null : tipoEntidad
        );
    }

    public void limpiarPasswords() {
        this.password = null;
        this.confirmarPassword = null;
    }

    static boolean vacio(String s) {
        return s == null || s.isBlank();
    }

    static String validarPassword(String password, String confirmacion) {
        if (password == null || password.length() < 8) {
            return "La contraseña tiene que tener al menos 8 caracteres.";
        }
        if (!password.equals(confirmacion)) {
            return "Las contraseñas no coinciden.";
        }
        return null;
    }
}
