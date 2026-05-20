package ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.util.stream.Collectors;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Contactable;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.MedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.TipoMedioDeContacto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

@Getter
public class EntidadBeneficiaria implements Contactable {
    private Long id;
    private String razonSocial;
    private String direccion;
    private String telefono;
    private List<Representante> representantes;
    private List<Necesidad> necesidades;
    private List<Necesidad> necesidadesRecurrentes;

    public EntidadBeneficiaria(Long id, String razonSocial, String direccion, String telefono,
       List<Representante> representantes, List<Necesidad> necesidades, List<Necesidad> necesidadesRecurrentes) {
        this.id = id;
        this.razonSocial = razonSocial;
        this.direccion = direccion;
        this.telefono = telefono;
        this.representantes = representantes != null ? representantes : new ArrayList<>();
        this.necesidades = necesidades != null ? necesidades : new ArrayList<>();
        this.necesidadesRecurrentes = necesidadesRecurrentes != null ? necesidadesRecurrentes : new ArrayList<>();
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
            this.necesidadesRecurrentes.add(necesidadRecurrente);
            necesidadRecurrente.setEntidad(this);
        }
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

