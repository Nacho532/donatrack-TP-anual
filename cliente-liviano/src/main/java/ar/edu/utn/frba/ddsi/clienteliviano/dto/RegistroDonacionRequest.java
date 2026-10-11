package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import java.util.List;

public record RegistroDonacionRequest(Long donanteId, String descripcionGeneral, List<BienRequest> bienes) {}
