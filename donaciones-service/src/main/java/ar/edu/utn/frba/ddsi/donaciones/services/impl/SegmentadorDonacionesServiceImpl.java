package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.BienInputDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.categorias.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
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
    public List<Donacion> segmentar(List<BienInputDTO> bienesInput, ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante donante) {
        if (bienesInput == null || bienesInput.isEmpty()) {
            throw new IllegalArgumentException("La carga no contiene ningún bien.");
        }

        Map<ClaveSegmentacion, Donacion> mapaSegmentado = new HashMap<>();

        for (BienInputDTO dto : bienesInput) {
            Subcategoria subcategoria = subcategoriaRepository.findById(dto.subcategoriaId())
                    .orElseThrow(() -> new IllegalArgumentException("La subcategoría con ID " + dto.subcategoriaId() + " no existe."));

            Categoria categoria = subcategoria.getCategoria();

            // Validar requerimientos de negocio de la categoría
            validarAtributosCategoria(dto, categoria);

            // Crear el objeto físico de dominio 'Bien'
            Bien nuevoBien = new Bien(dto.descripcion(), dto.cantidad(), dto.unidad());

            LocalDate fechaVencimientoClave = categoria.isEsPerecedero() ? dto.fechaVencimiento() : null;
            Boolean esNuevoClave = categoria.isRequiereEstado() ? dto.esNuevo() : null;

            ClaveSegmentacion clave = new ClaveSegmentacion(subcategoria.getId(), fechaVencimientoClave, esNuevoClave);

            if (mapaSegmentado.containsKey(clave)) {
                // Si ya existe la agrupación lógica, agregamos el bien físico (esto suma la cantidad automáticamente)
                mapaSegmentado.get(clave).agregarBien(nuevoBien);
            } else {
                // Si no existe, creamos el contenedor 'Donacion' y le asociamos el primer bien
                Donacion nuevaDonacion = new Donacion();
                nuevaDonacion.setUnidad(dto.unidad());
                nuevaDonacion.setSubcategoria(subcategoria);
                nuevaDonacion.setFechaVencimiento(fechaVencimientoClave);
                nuevaDonacion.setEsNuevo(esNuevoClave);
                nuevaDonacion.setDonante(donante);

                nuevaDonacion.agregarBien(nuevoBien);

                mapaSegmentado.put(clave, nuevaDonacion);
            }
        }

        return new ArrayList<>(mapaSegmentado.values());
    }

    private void validarAtributosCategoria(BienInputDTO bien, Categoria categoria) {
        if (categoria.isEsPerecedero() && bien.fechaVencimiento() == null) {
            throw new IllegalArgumentException("El bien '" + bien.descripcion() + "' requiere fecha de vencimiento.");
        }
        if (categoria.isRequiereEstado() && bien.esNuevo() == null) {
            throw new IllegalArgumentException("El bien '" + bien.descripcion() + "' requiere definir si es nuevo o usado.");
        }
    }

    private record ClaveSegmentacion(
            Long subcategoriaId,
            LocalDate fechaVencimiento,
            Boolean esNuevo
    ) {}
}