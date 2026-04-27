package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.cambioestado.CambioEstado;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import java.time.LocalDateTime;
import java.util.ArrayList;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.EstadoDonacion;
import java.util.List;
import lombok.Getter;

@Getter
public class Donacion {
    private Long id;
    private PersonaDonante donante;
    private String descripcionGeneral;
    private EstadoDonacion estado;
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaUltimaModificacion;
    private List<CambioEstado> historialEstados;
    private List<Bien> bienes;

    public void agregarTodosLosBienes(List<Bien> bienesRecibidos) {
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
