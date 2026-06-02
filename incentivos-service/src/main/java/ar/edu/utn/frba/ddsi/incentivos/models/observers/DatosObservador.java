package ar.edu.utn.frba.ddsi.incentivos.models.observers;

import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Insignia;

public record DatosObservador(
        Long idDonante,
        String nombreDonante,
        Insignia insignia,
        String contacto,
        String medio
) {
}
