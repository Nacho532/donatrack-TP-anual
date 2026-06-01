package ar.edu.utn.frba.ddsi.notificaciones.dto;

import java.time.LocalDateTime;
import lombok.Getter;

public record NotificacionResponse(String id, String estado, Integer intentosRealizados,String medio, String motivo, LocalDateTime fecha){}
