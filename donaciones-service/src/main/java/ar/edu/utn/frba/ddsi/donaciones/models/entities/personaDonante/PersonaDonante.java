package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoEntidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;
import ar.edu.utn.frba.ddsi.common.contacto.Contactable;
import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;

import java.time.LocalDateTime;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PersonaDonante implements Contactable {
    private Long id;
    private String nombre;
    private LocalDate fechaDeNacimiento;
    private TipoDocumento tipoDocumento;
    private String documento;
    private String direccion;
    private Genero genero;
    private String razonSocial;
    private TipoPersona tipoPersona;
    private TipoEntidad tipoEntidad;
    private String rubro;
    private List<MedioDeContacto> mediosDeContacto;
    private MedioDeContacto medioPredeterminado;
    private List<Representante> representantes;
    private LocalDateTime ultimaActividad;

    public PersonaDonante(Long id, String nombre, LocalDate fechaDeNacimiento,
      TipoDocumento tipoDocumento, String documento, String direccion, Genero genero, String razonSocial,
      TipoPersona tipoPersona, TipoEntidad tipoEntidad, String rubro,
      MedioDeContacto medioPredeterminado) {
        this.id = id;
        this.nombre = nombre;
        this.fechaDeNacimiento = fechaDeNacimiento;
        this.tipoDocumento = tipoDocumento;
        this.documento = documento;
        this.direccion = direccion;
        this.genero = genero;
        this.razonSocial = razonSocial;
        this.tipoPersona = tipoPersona;
        this.tipoEntidad = tipoEntidad;
        this.rubro = rubro;
        this.medioPredeterminado = medioPredeterminado;
        this.mediosDeContacto = new ArrayList<>();
        this.mediosDeContacto.add(medioPredeterminado);
        this.representantes = new ArrayList<>();
        this.ultimaActividad=LocalDateTime.now();
    }


    public void agregarMedio(MedioDeContacto nuevoMedio) {
        this.mediosDeContacto.add(nuevoMedio);

        // Si es el primer medio, se establece como predeterminado
        if (this.medioPredeterminado == null) {
            this.medioPredeterminado = nuevoMedio;
        }
    }

    public void agregarRepresentante(Representante nuevoRepresentante) {
        this.representantes.add(nuevoRepresentante);
    }

    @Override
    public List<MedioDeContacto> obtenerMediosContacto() {
        List<MedioDeContacto> medios = new ArrayList<>(mediosDeContacto);

        // Si es jurídica, sumar los correos de los representantes
        if (tipoPersona == TipoPersona.JURIDICA && representantes != null) {
            for (Representante rep : representantes) {
                medios.add(new MedioDeContacto(TipoMedioDeContacto.EMAIL, rep.getCorreoElectronico()));
            }
        }

        return medios;
    }

    @Override
    public List<MedioDeContacto> obtenerTodosMedioPorTipo(TipoMedioDeContacto tipo) {
        return obtenerMediosContacto().stream()
            .filter(m -> m.getMedio() == tipo)
            .collect(Collectors.toList());
    }
}


