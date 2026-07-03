package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.deposito.Deposito;
import ar.edu.utn.frba.ddsi.logistica.repositories.DepositoRepository;
import ar.edu.utn.frba.ddsi.logistica.services.DepositoService;
import org.springframework.stereotype.Service;

@Service
public class DepositoServiceImpl implements DepositoService {

    private final DepositoRepository depositoRepository;

    public DepositoServiceImpl(DepositoRepository depositoRepository) {
        this.depositoRepository = depositoRepository;
    }

    @Override
    public Deposito obtenerDeposito() {
        return depositoRepository.obtener()
                .orElseThrow(() -> new IllegalStateException("No hay un deposito cargado todavia."));
    }

    @Override
    public Deposito crearDeposito(Deposito deposito) {
        if (depositoRepository.obtener().isPresent()) {
            throw new IllegalStateException("Ya existe un deposito cargado. Usa PUT para actualizarlo.");
        }
        return depositoRepository.guardar(deposito);
    }

    @Override
    public Deposito actualizarDeposito(Deposito deposito) {
        obtenerDeposito();
        return depositoRepository.guardar(deposito);
    }

    @Override
    public void eliminarDeposito() {
        obtenerDeposito();
        depositoRepository.eliminar();
    }
}
