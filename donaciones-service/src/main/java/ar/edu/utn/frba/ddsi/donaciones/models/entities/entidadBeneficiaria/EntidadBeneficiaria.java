package ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.MedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Contactable;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EntidadBeneficiaria implements Contactable{
    private Long id;
    private String razonSocial;
    private String direccion;
    private String telefono;
    private List<Representante>  representantes = new ArrayList<>();
    private List<Necesidad> necesidades = new ArrayList<>();

    public EntidadBeneficiaria(Long id, String razonSocial, String direccion, String telefono, ArrayList<Representante> representantes, ArrayList<Necesidad> necesidades) {
        this.id = id;
        this.razonSocial = razonSocial;
        this.direccion = direccion;
        this.telefono = telefono;
        this.representantes = representantes;
        this.necesidades = necesidades;
    }


    public void agregarNecesidad(Necesidad necesidad){
        if (necesidad != null) {
            this.necesidades.add(necesidad);
            necesidad.setEntidad(this);
        }
    }
    public void agregarRepresentante(Representante representante){
        if (representante != null) {
            this.representantes.add(representante);
        }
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
        if (telefono != null) {
            medios.add(new MedioDeContacto(TipoMedioDeContacto.TELEFONO, telefono));
        }

        medios.addAll(ObtenerCorreosRepresentantes());

        return medios;
    }

    public ArrayList<MedioDeContacto> ObtenerCorreosRepresentantes() {
        ArrayList<MedioDeContacto> medios = new ArrayList<MedioDeContacto>();

        for (Representante rep : representantes) {
            medios.add(new MedioDeContacto(TipoMedioDeContacto.EMAIL, rep.getCorreoElectronico()));
        }

        return medios;
    }
}
