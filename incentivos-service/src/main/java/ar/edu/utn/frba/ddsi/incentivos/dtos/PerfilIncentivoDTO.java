package ar.edu.utn.frba.ddsi.incentivos.dtos;

import java.util.List;

public record PerfilIncentivoDTO(
        String categoria,
        List<InsigniaDTO> insignias,
        List<MisionDTO> misiones
) {}