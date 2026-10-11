package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.util.List;

public record PerfilIncentivoDTO(
        String categoria,
        List<InsigniaDTO> insignias,
        List<MisionDTO> misiones
) {}