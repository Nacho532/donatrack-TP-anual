package ar.edu.utn.frba.ddsi.logistica.dto;

import java.util.List;

public record ConfirmarRecepcionRequest(List<FotoDto> fotos, String usuarioResponsable) {}
