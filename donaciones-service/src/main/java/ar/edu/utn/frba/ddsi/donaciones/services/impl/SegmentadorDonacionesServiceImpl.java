package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.BienInputDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida;
import ar.edu.utn.frba.ddsi.donaciones.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.SegmentadorDonacionesService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Service
public class SegmentadorDonacionesServiceImpl implements SegmentadorDonacionesService {

    private final SubcategoriaRepository subcategoriaRepository;

    public SegmentadorDonacionesServiceImpl(SubcategoriaRepository subcategoriaRepository) {
        this.subcategoriaRepository = subcategoriaRepository;
    }

    @Override
    public List<DonacionIndependiente> segmentar(List<BienInputDTO> bienesInput, ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante donante) {
        if (bienesInput == null || bienesInput.isEmpty()) {
            throw new IllegalArgumentException("La carga no contiene ningún bien.");
        }

        // 1. FASE DE PRE-VALIDACIÓN (Fail-Fast)
        // Verificamos la validez de toda la carga antes de realizar cualquier operación de negocio
        for (BienInputDTO dto : bienesInput) {
            Subcategoria sub = subcategoriaRepository.findById(dto.subcategoriaId())
                    .orElseThrow(() -> new ResourceNotFoundException("La subcategoría con ID " + dto.subcategoriaId() + " no existe."));

            Categoria cat = sub.getCategoria();

            // Validación de fecha de vencimiento para perecederos
            if (cat.isEsPerecedero() && dto.fechaVencimiento() == null) {
                throw new BusinessException("El bien '" + dto.descripcion() + "' bajo la categoría '" + cat.getNombre() + "' es perecedero y requiere una fecha de vencimiento.");
            }

            // Un perecedero ya vencido no se recibe (flujo de error 2): no se persiste nada del lote
            if (dto.fechaVencimiento() != null && dto.fechaVencimiento().isBefore(LocalDate.now())) {
                throw new BusinessException("El bien '" + dto.descripcion() + "' tiene fecha de vencimiento "
                        + dto.fechaVencimiento() + ", anterior a hoy: no se puede recibir un bien vencido.");
            }

            // Validación de estado de uso para categorías que lo requieren
            if (cat.isRequiereEstado() && dto.esNuevo() == null) {
                throw new BusinessException("El bien '" + dto.descripcion() + "' bajo la categoría '" + cat.getNombre() + "' requiere que se defina si es nuevo o usado.");
            }
        }

        // 2. FASE DE SEGMENTACIÓN Y AGRUPACIÓN
        // Ya que la carga es 100% consistente, realizamos el procesamiento
        Map<ClaveSegmentacion, DonacionIndependiente> mapaSegmentado = new HashMap<>();

        for (BienInputDTO dto : bienesInput) {
            // Los opcionales se obtienen de forma segura porque fueron validados en el paso anterior
            Subcategoria subcategoria = subcategoriaRepository.findById(dto.subcategoriaId()).get();
            Categoria categoria = subcategoria.getCategoria();

            Bien nuevoBien = new Bien(dto.descripcion(), dto.cantidad(), dto.unidad());

            LocalDate fechaVencimientoClave = categoria.isEsPerecedero() ? dto.fechaVencimiento() : null;
            Boolean esNuevoClave = categoria.isRequiereEstado() ? dto.esNuevo() : null;

            // La unidad es parte de la clave: cantidadTotal suma las cantidades de los bienes, y sumar kg con
            // paquetes daría un total sin sentido (y la cobertura de la necesidad saldría mal)
            ClaveSegmentacion clave = new ClaveSegmentacion(subcategoria.getId(), dto.unidad(), fechaVencimientoClave, esNuevoClave);

            if (mapaSegmentado.containsKey(clave)) {
                mapaSegmentado.get(clave).agregarBien(nuevoBien);
            } else {
                DonacionIndependiente nuevaDonacionIndependiente = new DonacionIndependiente();
                nuevaDonacionIndependiente.setUnidad(dto.unidad());
                nuevaDonacionIndependiente.setSubcategoria(subcategoria);
                nuevaDonacionIndependiente.setFechaVencimiento(fechaVencimientoClave);
                nuevaDonacionIndependiente.setEsNuevo(esNuevoClave);
                nuevaDonacionIndependiente.setDonante(donante);

                nuevaDonacionIndependiente.agregarBien(nuevoBien);

                mapaSegmentado.put(clave, nuevaDonacionIndependiente);
            }

            // La foto del bien queda en la donación independiente a la que fue a parar ese bien
            if (dto.foto() != null) {
                mapaSegmentado.get(clave).agregarFoto(new Foto(dto.foto().archivoId().trim(), dto.foto().nombre()));
            }
        }

        return new ArrayList<>(mapaSegmentado.values());
    }

    private record ClaveSegmentacion(
            Long subcategoriaId,
            UnidadMedida unidad,
            LocalDate fechaVencimiento,
            Boolean esNuevo
    ) {}
}