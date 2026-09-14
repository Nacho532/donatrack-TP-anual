package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.ContextoDonacion;
import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.MisionCompletada;
import ar.edu.utn.frba.ddsi.incentivos.models.observers.Impl.ObservadorN8n;
import ar.edu.utn.frba.ddsi.incentivos.models.observers.Impl.ObservadorNotificacion;
import ar.edu.utn.frba.ddsi.incentivos.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.DonanteRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
public class IncentivosService {

    private CategoriaRepository categoriaRepository;
    private DonanteRepository donanteRepository;
    private DonacionRepository donacionRepository;
    //private MisionCompletadaRepository misionCompletadaRepository;

    private ObservadorN8n observadorN8n;
    private ObservadorNotificacion observadorNotificacion;

    public void agregarDonacion(CrearDonacionRequest dto) {
        Donante donanteEncontrado = donanteRepository
                .findById(dto.donanteId())
                .orElseGet(() -> crearNuevoDonante(dto));

        Donacion nuevaDonacion = new Donacion(
                dto.idDonacion(),
                dto.donanteId(),
                dto.cantidadBienes(),
                dto.categoria(),
                dto.fecha());

        donacionRepository.save(nuevaDonacion);

        ContextoDonacion contextoActual =
                crearContextoActual(donanteEncontrado.getIdDonante(), nuevaDonacion);

        actualizarMisionDonante(donanteEncontrado, contextoActual);

        donanteRepository.save(donanteEncontrado);
    }

    public List<Insignia> buscarInsignias(UUID idDonante) {
        Optional<Donante> donante = donanteRepository.findById(idDonante);
        return donante.get().getInsignias();
    }

    private Donante crearNuevoDonante(CrearDonacionRequest dto) {
        Categoria primerCategoria = categoriaRepository.findByOrden(1)
                .orElseThrow(() -> new IllegalStateException("No existe categoría con orden 1"));
        Donante nuevo = Donante.nuevo(
                dto.donanteId(),
                dto.nombre(),
                dto.contacto(),
                dto.medio(),
                primerCategoria);
        nuevo.agregarObservador(observadorN8n);
        nuevo.agregarObservador(observadorNotificacion);
        return nuevo;
    }

    private ContextoDonacion crearContextoActual(UUID id, Donacion donacionActual) {
        return new ContextoDonacion(
                donacionActual,
                donacionRepository.findByDonanteId(id));
    }

    private void actualizarMisionDonante(Donante donante, ContextoDonacion contexto) {
        Mision mision = donante.getMisionActual();
        mision.getCondicionMision().actualizarProgreso(donante.getProgresoActual(), contexto);

        if (mision.getCondicionMision().seCumplio(donante.getProgresoActual())) {
            MisionCompletada completada = new MisionCompletada(
                    donante.getNombreDonante(),
                    donante.getIdDonante(),
                    mision.getId(),
                    LocalDate.now());

            //misionCompletadaRepository.gu(completada);
            donante.completarMisionActual();
        }

        if (donante.completoTodasLasMisiones()) {
            categoriaRepository.findFirstByOrdenGreaterThanOrderByOrdenAsc(donante.getCategoriaActual().getOrden())
                    .ifPresent(donante::subirCategoria);
        }
    }
}