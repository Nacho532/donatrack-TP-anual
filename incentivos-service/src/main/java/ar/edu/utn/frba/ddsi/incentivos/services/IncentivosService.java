package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dtos.CrearDonacionRequest;
import ar.edu.utn.frba.ddsi.incentivos.dtos.InsigniaDTO;
import ar.edu.utn.frba.ddsi.incentivos.dtos.MisionDTO;
import ar.edu.utn.frba.ddsi.incentivos.dtos.PerfilIncentivoDTO;
import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.ContextoDonacion;
import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.MisionCompletada;
import ar.edu.utn.frba.ddsi.incentivos.models.observers.Impl.ObservadorN8n;
import ar.edu.utn.frba.ddsi.incentivos.models.observers.Impl.ObservadorNotificacion;
import ar.edu.utn.frba.ddsi.incentivos.models.observers.ObservadorInsignia;
import ar.edu.utn.frba.ddsi.incentivos.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.MisionCompletadaRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class IncentivosService {
    private CategoriaRepository categoriaRepository;
    private DonanteRepository donanteRepository;
    private DonacionRepository donacionRepository;
    private MisionCompletadaRepository misionCompletadaRepository;

    private ObservadorN8n observadorN8n;
    private ObservadorNotificacion observadorNotificacion;

    public void agregarDonacion(CrearDonacionRequest dto){
        Donante donanteEncontrado = donanteRepository
                .buscarPorId(dto.donanteId())
                .orElseGet(() -> crearNuevoDonante(dto));

        Donacion nuevaDonacion =
                new Donacion(dto.idDonacion(),
                        dto.donanteId(),dto.cantidadBienes()
                        ,dto.categoria(),dto.fecha());

        donacionRepository.guardar(nuevaDonacion);

        ContextoDonacion contextoActual =
                crearContextoActual(donanteEncontrado.getIdDonante(), nuevaDonacion);

        actualizarMisionDonante(donanteEncontrado,contextoActual);

        donanteRepository.guardar(donanteEncontrado);
    }

    public List<Insignia> buscarInsignias(Long idDonante){
        Optional<Donante> donante = donanteRepository.buscarPorId(idDonante);
        return donante.get().getInsignias();
    }

    private Donante crearNuevoDonante(CrearDonacionRequest dto) {
        Categoria primerCategoria = categoriaRepository.buscarPorOrden(1);
        Donante nuevo = Donante.nuevo(dto.donanteId(),dto.nombre()
                ,dto.contacto()
                ,dto.medio(),
                primerCategoria);
        nuevo.agregarObservador(observadorN8n);
        nuevo.agregarObservador(observadorNotificacion);
        return nuevo;
    }

    private ContextoDonacion crearContextoActual(long id,Donacion donacionActual){
        return new ContextoDonacion(donacionActual
        ,donacionRepository.obtenerDonacionesDonante(id));
    }

    private void actualizarMisionDonante(Donante donante, ContextoDonacion contexto){
        Mision mision = donante.getMisionActual();
        mision.getCondicionMision()
                .actualizarProgreso(donante.getProgresoActual(),contexto);

        if (mision.getCondicionMision().seCumplio(donante.getProgresoActual())){

            MisionCompletada completada = new MisionCompletada(
                    donante.getNombreDonante(),
                    donante.getIdDonante()
                    ,mision.getId()
                    , LocalDate.now());

            misionCompletadaRepository.guardar(completada);

            donante.completarMisionActual();
        }

        if (donante.completoTodasLasMisiones()){
            categoriaRepository.getSiguiente(donante.getCategoriaActual())
                    .ifPresent(donante::subirCategoria);

        }
    }

    public PerfilIncentivoDTO obtenerPerfilParaFrontend(Long id) {
        Donante donante = donanteRepository.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Donante no encontrado"));

        String nombreCategoria = donante.getCategoriaActual() != null
                ? donante.getCategoriaActual().getNombre()
                : "Sin Categoría";

        List<InsigniaDTO> insigniasDTO = donante.getInsignias().stream()
                .map(insignia -> {
                    Mision misionDeInsignia = insignia.getMision();
                    return new InsigniaDTO(
                            misionDeInsignia.getNombre(),
                            "",
                            null
                    );
                })
                .toList();

        List<MisionDTO> misionesDTO = new ArrayList<>();
        Mision misionActual = donante.getMisionActual();

        if (misionActual != null && !donante.completoTodasLasMisiones()) {
            double progresoValor = donante.getProgresoActual() != null
                    ? donante.getProgresoActual().getAcumulado()
                    : 0.0;

            double objetivoValor = 100.0;

            misionesDTO.add(new MisionDTO(
                    misionActual.getNombre(),
                    "",
                    progresoValor,
                    objetivoValor
            ));
        }
        return new PerfilIncentivoDTO(nombreCategoria, insigniasDTO, misionesDTO);
    }
}