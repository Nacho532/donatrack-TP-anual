package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.models.entities.deposito.Deposito;

public interface DepositoService {
    Deposito obtenerDeposito();
    Deposito crearDeposito(Deposito deposito);
    Deposito actualizarDeposito(Deposito deposito);
    void eliminarDeposito();
}
