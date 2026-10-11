package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.util.List;

public record CategoriaDTO(
        Long id,
        String nombre,
        List<SubcategoriaDTO> subcategorias,
        boolean requiereEstado,
        boolean esPerecedero
) {
    public CategoriaDTO conSubcategorias(List<SubcategoriaDTO> subcategorias) {
        return new CategoriaDTO(id, nombre, subcategorias,requiereEstado, esPerecedero);
    }
}
