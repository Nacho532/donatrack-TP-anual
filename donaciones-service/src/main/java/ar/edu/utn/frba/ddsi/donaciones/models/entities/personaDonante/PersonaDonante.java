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
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CollectionId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "donante")
public class PersonaDonante implements Contactable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "fecha_de_nacimiento", nullable = true)
    private LocalDate fechaDeNacimiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento",length = 20)
    private TipoDocumento tipoDocumento;

    @Column(name = "numero_documento",length = 20)
    private String documento;

    @Column(name = "direccion",nullable = false,length = 100)
    private String direccion;

    @Enumerated(EnumType.STRING)
    @Column(name = "genero",length = 20)
    private Genero genero;

    @Column(name = "razon_social",length = 100)
    private String razonSocial;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_persona",nullable = false,length = 20)
    private TipoPersona tipoPersona;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_entidad",length = 30)
    private TipoEntidad tipoEntidad;

    @Column(name = "rubro",length = 100)
    private String rubro;


    private List<MedioDeContacto> mediosDeContacto;
    //private MedioDeContacto medioPredeterminado;
    private List<Representante> representantes;

    @Column(name = "ultima_actividad")
    private LocalDateTime ultimaActividad;

    public PersonaDonante(String nombre, LocalDate fechaDeNacimiento,
      TipoDocumento tipoDocumento, String documento, String direccion, Genero genero, String razonSocial,
      TipoPersona tipoPersona, TipoEntidad tipoEntidad, String rubro,
      MedioDeContacto medioPredeterminado) {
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
        //this.medioPredeterminado = medioPredeterminado;
        this.mediosDeContacto = new ArrayList<>();
        this.mediosDeContacto.add(medioPredeterminado);
        this.representantes = new ArrayList<>();
        this.ultimaActividad=LocalDateTime.now();
    }


    public void agregarMedio(MedioDeContacto nuevoMedio) {
        this.mediosDeContacto.add(nuevoMedio);

        // Si es el primer medio, se establece como predeterminado
        //if (this.medioPredeterminado == null) {
        //    this.medioPredeterminado = nuevoMedio;
        //}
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


