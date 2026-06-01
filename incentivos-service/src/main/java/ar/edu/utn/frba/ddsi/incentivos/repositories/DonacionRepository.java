package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.Donacion;

import java.util.List;
import java.util.Optional;

public interface DonacionRepository {
    public Optional<Donacion> buscarPorId(long id);
    public void guardar(Donacion donacion);
    public List<Donacion> obtenerDonacionesDonante(long idDonante);
}
