package ar.edu.utn.frba.ddsi.notificaciones.dto.eventos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** donaciones.vinculo.codigo: código para confirmar el email antes de vincular una cuenta con un perfil existente. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CodigoVinculoEvent(String email, String nombre, String codigo, int minutosVigencia) {}
