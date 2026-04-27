package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;
import ar.edu.utn.frba.ddsi.common.domain.MedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoEntidad;
import ar.edu.utn.frba.ddsi.common.domain.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;
import ar.edu.utn.frba.ddsi.common.domain.Contactable;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;
import java.util.Optional;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PersonaDonante implements Contactable {
    private long id;
    private String correoElectronico;
    private List<MedioDeContacto> mediosDeContacto;
    private String nombre;
    private LocalDate fechaDeNacimiento;
    private String direccion;
    private Genero genero;
    private String razonSocial;
    private TipoPersona tipoPersona;
    private TipoEntidad tipoEntidad;
    private String rubro;
    private String documento;
    private List<Representante> representantes;

    public PersonaDonante() {
        this.mediosDeContacto = new ArrayList<>();
        this.representantes = new ArrayList<>();
    }

    public PersonaDonante(long id, String correoElectronico, String nombre, LocalDate fechaDeNacimiento, String direccion, Genero genero, String razonSocial, TipoPersona tipoPersona, TipoEntidad tipoEntidad, String rubro, String documento) {
        this.id = id;
        this.correoElectronico = correoElectronico;
        this.nombre = nombre;
        this.fechaDeNacimiento = fechaDeNacimiento;
        this.direccion = direccion;
        this.genero = genero;
        this.razonSocial = razonSocial;
        this.tipoPersona = tipoPersona;
        this.tipoEntidad = tipoEntidad;
        this.rubro = rubro;
        this.documento = documento;
        this.mediosDeContacto = new ArrayList<>();
        this.representantes = new ArrayList<>();
    }

    public void agregarMedio(MedioDeContacto nuevoMedio){
        this.mediosDeContacto.add(nuevoMedio);
    }

    public void agregarRepresentante(Representante nuevoRepresentante){
        this.representantes.add(nuevoRepresentante);
    }

    @Override
    public Optional<MedioDeContacto> obtenerMedioPorTipo(TipoMedioDeContacto tipo) {
        return obtenerMediosContacto().stream()
            .filter(m -> m.getMedio() == tipo)
            .findFirst();
    }

    @Override
    public ArrayList<MedioDeContacto> obtenerMediosContacto() {
        ArrayList<MedioDeContacto> medios = new ArrayList<>();

        // El correo es obligatorio
        medios.add(new MedioDeContacto(TipoMedioDeContacto.EMAIL, correoElectronico));

        // Los medios opcionales (teléfono, WhatsApp, etc.)
        if (mediosDeContacto != null) {
            medios.addAll(mediosDeContacto);
        }

        // Si es jurídica, sumar los correos de los representantes
        if (tipoPersona == TipoPersona.JURIDICA && representantes != null) {
            for (Representante rep : representantes) {
                medios.add(new MedioDeContacto(TipoMedioDeContacto.EMAIL, rep.getCorreoElectronico()));
            }
        }

        return medios;
    }
}
