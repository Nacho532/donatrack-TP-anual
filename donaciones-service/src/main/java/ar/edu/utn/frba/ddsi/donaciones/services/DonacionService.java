package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonaciones;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonacionResumidaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonacionesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.PatchDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

import java.time.LocalDateTime;
import java.util.List;

public interface DonacionService {
    public DonacionesResponse registrarDonacion(DatosRecibidosDonaciones request);
    public List<DonacionResumidaDTO> obtenerTodas();
    public DonacionResumidaDTO obtenerPorId(Long id);
    public DonacionResumidaDTO actualizar(Long id, DonacionIndependiente actualizacion);
    public DonacionResumidaDTO actualizarParcial(Long id, PatchDonacionDTO patchData);
    /** El camión salió con la donación (evento de inicio de ruta de logística). Si ya avanzó, no hace nada. */
    void marcarEnTraslado(Long donacionId, String linkSeguimiento);
    void marcarEntregada(Long donacionId, String patenteCamion, LocalDateTime fechaEntrega);
    void marcarEntregaFallida(Long donacionId, String motivo);
    List<DonacionResumidaDTO> obtenerPorEstados(List<EstadoDonacion> estados);
    DonacionResumidaDTO darDeBaja(Long id, String motivo, String usuarioResponsable);
    List<DonacionResumidaDTO> buscar(Long donanteId, Long entidadId, List<EstadoDonacion> estados, Long categoriaId, List<Long> subcategoriaIds);
}
