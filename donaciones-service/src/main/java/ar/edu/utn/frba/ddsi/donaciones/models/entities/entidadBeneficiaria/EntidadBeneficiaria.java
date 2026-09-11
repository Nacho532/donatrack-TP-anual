package ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import java.util.UUID;
import java.util.stream.Collectors;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;
import ar.edu.utn.frba.ddsi.common.contacto.Contactable;
import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "entidad_beneficiaria")
public class EntidadBeneficiaria implements Contactable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "razon_social")
    private String razonSocial;

    @Column(name = "direccion")
    private String direccion;

    @Column(name = "telefono")
    private String telefono;

    @OneToMany(mappedBy = "entidadBeneficiaria", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Representante> representantes= new ArrayList<>();

    @OneToMany(mappedBy = "entidad", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Necesidad> necesidades;



    public EntidadBeneficiaria(UUID id, String razonSocial, String direccion, String telefono,
       List<Representante> representantes, List<Necesidad> necesidades) {
        this.id = id;
        this.razonSocial = razonSocial;
        this.direccion = direccion;
        this.telefono = telefono;
        this.representantes = representantes != null ? representantes : new ArrayList<>();
        this.necesidades = necesidades != null ? necesidades : new ArrayList<>();

    }

    public void agregarNecesidad(Necesidad necesidad) {
        if (necesidad != null) {
            this.necesidades.add(necesidad);
            necesidad.setEntidad(this);
        }
    }

    public void agregarRepresentante(Representante representante) {
        if (representante != null) {
            this.representantes.add(representante);
        }
    }

    public void agregarNecesidadRecurrente(Necesidad necesidadRecurrente) {
        if (necesidadRecurrente != null) {
            this.necesidades.add(necesidadRecurrente);
            necesidadRecurrente.setEntidad(this);
        }
    }
    @Transient
    public List<Necesidad> getNecesidadesRecurrentes() {
        return this.necesidades.stream()
                .filter(n -> n.getTipo() == TipoNecesidad.RECURRENTE)
                .collect(Collectors.toList());
    }
    @Override
    public List<MedioDeContacto> obtenerMediosContacto() {
        List<MedioDeContacto> medios = new ArrayList<>();

        if (telefono != null) {
            medios.add(new MedioDeContacto(TipoMedioDeContacto.TELEFONO, telefono));
        }

        for (Representante rep : representantes) {
            medios.add(new MedioDeContacto(TipoMedioDeContacto.EMAIL, rep.getCorreoElectronico()));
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

