package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;
import java.util.UUID;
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

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "persona_donante")
public class PersonaDonante implements Contactable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nullable: las personas jurídicas no tienen nombre (usan razón social)
    @Column(name = "nombre", length = 100)
    private String nombre;

    // Nullable: las personas jurídicas no tienen apellido
    @Column(name = "apellido", length = 100)
    private String apellido;

    @Column(name = "fecha_de_nacimiento", nullable = true)
    private LocalDate fechaDeNacimiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento",length = 20)
    private TipoDocumento tipoDocumento;

    @Column(name = "documento",length = 20)
    private String documento;

    // Nullable: la importación masiva por CSV no trae dirección
    @Column(name = "direccion",length = 100)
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

    // Todos los medios de contacto del donante: tabla donante_medio_contacto (FK donante_id)
    @ElementCollection
    @CollectionTable(name = "donante_medio_contacto", joinColumns = @JoinColumn(name = "donante_id"))
    private List<MedioDeContacto> mediosDeContacto = new ArrayList<>();

    // Desnormalización: el medio predeterminado se guarda en la misma fila del donante
    // (medio_predet_tipo / medio_predet_valor) para no tener que ir a la tabla de
    // colección cada vez que se lo notifica (es la lectura más frecuente).
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "medio", column = @Column(name = "medio_predet_tipo", length = 20)),
            @AttributeOverride(name = "contacto", column = @Column(name = "medio_predet_valor"))
    })
    private MedioDeContacto medioPredeterminado;

    // Sólo para personas jurídicas: tabla representante_donante_juridico (FK donante_id)
    @ElementCollection
    @CollectionTable(name = "representante_donante_juridico", joinColumns = @JoinColumn(name = "donante_id"))
    private List<Representante> representantes = new ArrayList<>();

    @Column(name = "ultima_actividad")
    private LocalDateTime ultimaActividad;

    // Id del usuario en authentication-service. Nullable: los donantes importados por CSV
    // o dados de alta por un admin todavía no tienen cuenta.
    @Column(name = "usuario_id", unique = true)
    private UUID usuarioId;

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
        this.medioPredeterminado = medioPredeterminado;
        this.mediosDeContacto = new ArrayList<>();
        if (medioPredeterminado != null) {
            this.mediosDeContacto.add(medioPredeterminado);
        }
        this.representantes = new ArrayList<>();
        this.ultimaActividad=LocalDateTime.now();
    }


    public void agregarMedio(MedioDeContacto nuevoMedio) {
        if (nuevoMedio == null || this.mediosDeContacto.contains(nuevoMedio)) {
            return;
        }
        this.mediosDeContacto.add(nuevoMedio);

        // Si es el primer medio, se establece como predeterminado
        if (this.medioPredeterminado == null) {
            this.medioPredeterminado = nuevoMedio;
        }
    }

    /**
     * Deja un solo teléfono: el nuevo reemplaza a los anteriores (importación masiva: actualizar los datos del donante).
     * Si el medio predeterminado era un teléfono, pasa a ser el nuevo.
     */
    public void reemplazarTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            return;
        }
        MedioDeContacto nuevo = new MedioDeContacto(TipoMedioDeContacto.TELEFONO, telefono);
        boolean predeterminadoEraTelefono = this.medioPredeterminado != null
                && this.medioPredeterminado.getMedio() == TipoMedioDeContacto.TELEFONO;
        this.mediosDeContacto.removeIf(m -> m.getMedio() == TipoMedioDeContacto.TELEFONO);
        this.mediosDeContacto.add(nuevo);
        if (predeterminadoEraTelefono) {
            this.medioPredeterminado = nuevo;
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



