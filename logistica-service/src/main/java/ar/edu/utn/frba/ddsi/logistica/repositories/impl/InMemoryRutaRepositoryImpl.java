package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.HistorialEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryRutaRepositoryImpl implements RutaRepository {

    private final List<Ruta> dbRutas = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();
    private final GeneradorIdSecuencial generadorIdEntrega = new GeneradorIdSecuencial();
    private final GeneradorIdSecuencial generadorIdHistorial = new GeneradorIdSecuencial();

    @Override
    public Ruta save(Ruta ruta) {
        if (ruta.getId() == null) {
            ruta.setId(generadorId.siguiente());
        } else {
            dbRutas.removeIf(r -> r.getId().equals(ruta.getId()));
        }
        for (Entrega entrega : ruta.getEntregas()) {
            if (entrega.getId() == null) {
                entrega.setId(generadorIdEntrega.siguiente());
            }
            for (HistorialEntrega historial : entrega.getHistorial()) {
                if (historial.getId() == null) {
                    historial.setId(generadorIdHistorial.siguiente());
                }
            }
        }
        dbRutas.add(ruta);
        return ruta;
    }

    @Override
    public List<Ruta> findAll() {
        return new ArrayList<>(dbRutas);
    }

    @Override
    public Optional<Ruta> findById(Long id) {
        return dbRutas.stream().filter(r -> r.getId().equals(id)).findFirst();
    }
}
