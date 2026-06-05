package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryDonacionRepositoryImpl implements DonacionRepository {

    private final List<DonacionIndependiente> dbDonaciones = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public Optional<DonacionIndependiente> findById(Long id) {
        return dbDonaciones.stream()
                .filter(d -> d.getId().equals(id))
                .findFirst();
    }

    @Override
    public DonacionIndependiente save(DonacionIndependiente donacionIndependiente) {
        if (donacionIndependiente.getId() == null) {
            // Asignación crucial del ID secuencial autogenerado
            donacionIndependiente.setId(generadorId.siguiente());
            dbDonaciones.add(donacionIndependiente);
            return donacionIndependiente;
        }
        // Si ya existe (tiene ID), simulamos un update eliminando la versión anterior y guardando la nueva
        delete(donacionIndependiente);
        dbDonaciones.add(donacionIndependiente);
        return donacionIndependiente;
    }

    @Override
    public void delete(DonacionIndependiente donacionIndependiente) {
        if (donacionIndependiente.getId() == null) {
            return;
        }
        dbDonaciones.removeIf(d -> d.getId().equals(donacionIndependiente.getId()));
    }

    @Override
    public List<DonacionIndependiente> findAll() {
        return new ArrayList<>(dbDonaciones);
    }


    @Override
    public List<DonacionIndependiente> findByEstado(EstadoDonacion estado) {
        return dbDonaciones.stream()
                .filter(d -> d.getEstado() == estado)
                .toList();
    }

    @Override
    public long countDonacionesEntregadasAEntidadDesde(Long entidadId, LocalDateTime haceUnTrimestre) {
        return dbDonaciones.stream()
                .filter((d-> d.getEstado() == EstadoDonacion.ASIGNADA))
                .filter(d->d.getNecesidadConfirmada()!= null &&
                        d.getNecesidadConfirmada().getEntidad().getId().equals(entidadId))
                .filter(d->d.getFechaAsignacion().isAfter(haceUnTrimestre))
                .count();
    }
}
