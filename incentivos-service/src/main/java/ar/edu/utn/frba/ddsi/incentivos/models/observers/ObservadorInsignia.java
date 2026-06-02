package ar.edu.utn.frba.ddsi.incentivos.models.observers;

import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Insignia;

public interface ObservadorInsignia {
    public void serNotificadoDe(String nombre,long idDonante,Insignia insignia);
}
