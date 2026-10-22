package ar.edu.utn.frba.ddsi.authentication.dto.eventos;

import java.util.UUID;

/** Lo publica donaciones por cada donante importado por CSV que todavía no tiene cuenta. */
public record DonanteImportadoEvent(Long donanteId, String email, UUID importacionId) {}
