package ar.edu.utn.frba.ddsi.incentivos.models.observers;

import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Insignia;

import java.util.UUID;

public record DatosObservador(
        UUID idDonante,
        String nombreDonante,
        Insignia insignia,
        String contacto,
        String medio
) {
}
