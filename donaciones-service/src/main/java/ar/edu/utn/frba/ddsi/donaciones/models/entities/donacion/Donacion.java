package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.cambioestado.CambioEstado;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import java.time.LocalDateTime;
import java.util.ArrayList;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.EstadoDonacion;
import lombok.Getter;

@Getter
public class Donacion {
    private Long id;
    private PersonaDonante donante;
    private String descripcionGeneral;
    private EstadoDonacion estado;
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaUltimaModificacion;
    private ArrayList<CambioEstado> historialEstados = new ArrayList<CambioEstado>();
    private ArrayList<Bien> bienes = new ArrayList<Bien>();

    public void agregarTodosLosBienes(ArrayList<Bien> bienesRecibidos) {
        this.bienes.addAll(bienesRecibidos);
    }

    public void agregarEstado(CambioEstado estadoDonacion) {
        this.historialEstados.add(estadoDonacion);
    }

    public void cambiarEstado(EstadoDonacion nuevoEstado, String motivo, String usuarioResponsable) {
        CambioEstado cambioEstado = new CambioEstado(this.estado, nuevoEstado, motivo, usuarioResponsable);
        this.historialEstados.add(cambioEstado);
        this.estado = nuevoEstado;
    }
}
