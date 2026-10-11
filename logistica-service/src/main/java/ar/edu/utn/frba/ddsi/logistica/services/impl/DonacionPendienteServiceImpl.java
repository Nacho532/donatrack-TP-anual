package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.LogisticaDonacionRequest;
import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;
import ar.edu.utn.frba.ddsi.logistica.repositories.DonacionPendienteRepository;
import ar.edu.utn.frba.ddsi.logistica.services.DonacionPendienteService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonacionPendienteServiceImpl implements DonacionPendienteService {

    private final DonacionPendienteRepository donacionPendienteRepository;

    public DonacionPendienteServiceImpl(DonacionPendienteRepository donacionPendienteRepository) {
        this.donacionPendienteRepository = donacionPendienteRepository;
    }

    @Override
    public void recibirDonacionAsignada(LogisticaDonacionRequest request) {
        DonacionAEntregar donacionAEntregar = new DonacionAEntregar(
                request.donacionId(),
                request.entidadBeneficiariaId(),
                request.donanteId(),
                request.direccionEntrega(),
                request.subcategoria(),
                request.cantidad(),
                request.volumenM3()
        );
        donacionPendienteRepository.guardar(donacionAEntregar);
    }

    @Override
    public List<DonacionAEntregar> obtenerPendientes() {
        return donacionPendienteRepository.obtenerTodas();
    }

    @Override
    public List<DonacionAEntregar> obtenerPorRevisionManual(boolean requiereRevisionManual) {
        return donacionPendienteRepository.findByRequiereRevisionManual(requiereRevisionManual);
    }

    @Override
    public List<DonacionAEntregar> obtenerPendientesDeEntidad(Long entidadId) {
        return donacionPendienteRepository.findByEntidad(entidadId);
    }
}
