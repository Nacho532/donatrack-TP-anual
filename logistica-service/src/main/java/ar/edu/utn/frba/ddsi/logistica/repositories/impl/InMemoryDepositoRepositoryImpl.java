package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.deposito.Deposito;
import ar.edu.utn.frba.ddsi.logistica.repositories.DepositoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class InMemoryDepositoRepositoryImpl implements DepositoRepository {

    private Deposito deposito;

    @Override
    public Optional<Deposito> obtener() {
        return Optional.ofNullable(deposito);
    }

    @Override
    public Deposito guardar(Deposito nuevoDeposito) {
        nuevoDeposito.setId(1L);
        this.deposito = nuevoDeposito;
        return deposito;
    }

    @Override
    public void eliminar() {
        this.deposito = null;
    }
}
