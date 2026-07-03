package ar.edu.utn.frba.ddsi.logistica.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.deposito.Deposito;

import java.util.Optional;

public interface DepositoRepository {
    Optional<Deposito> obtener();
    Deposito guardar(Deposito deposito);
    void eliminar();
}
