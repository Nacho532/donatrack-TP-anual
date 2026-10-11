package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.RegistroUbicacion;
import ar.edu.utn.frba.ddsi.logistica.repositories.RegistroUbicacionRepository;
import dev.morphia.Datastore;
import org.springframework.stereotype.Repository;

@Repository
public class RegistroUbicacionRepositoryImpl implements RegistroUbicacionRepository {

    private final Datastore datastore;

    public RegistroUbicacionRepositoryImpl(Datastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public void guardar(RegistroUbicacion registro) {
        datastore.insert(registro);
    }
}
