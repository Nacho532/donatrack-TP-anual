package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.Donacion;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DonacionRepository {
    public Optional<Donacion> buscarPorId(UUID id);
    public void guardar(Donacion donacion);
    public List<Donacion> obtenerDonacionesDonante(UUID idDonante);
}
