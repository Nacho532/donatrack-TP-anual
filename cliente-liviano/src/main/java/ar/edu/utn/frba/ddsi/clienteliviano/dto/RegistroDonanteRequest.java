package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.time.LocalDate;
import java.util.List;

public record RegistroDonanteRequest(
        String nombre,
        LocalDate fechaDeNacimiento,
        String documento,
        String direccion,
        String tipoDocumento,
        String genero,
        String razonSocial,
        String tipoPersona,
        String rubro,
        List<MedioDeContactoDTO> mediosDeContacto,
        MedioDeContactoDTO medioPredeterminado,
        List<RepresentanteDTO> representantes,
        String tipoEntidad
) {}