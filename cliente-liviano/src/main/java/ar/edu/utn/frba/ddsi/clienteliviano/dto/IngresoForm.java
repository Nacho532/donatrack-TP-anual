package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter @Setter
public class IngresoForm {
    private Long donanteId;
    private String descripcionGeneral;
    private List<BienForm> bienes = new ArrayList<>();

    public String validar() {
        if (donanteId == null) {
            return "Identificá al donante antes de registrar el ingreso.";
        }
        List<BienForm> cargados = bienesCargados();
        if (cargados.isEmpty()) {
            return "Agregá al menos un bien.";
        }
        for (BienForm b : cargados) {
            if (b.getSubcategoriaId() == null || b.getUnidad() == null
                    || b.getCantidad() == null || b.getCantidad() <= 0) {
                return "Cada bien necesita subcategoría, unidad y una cantidad mayor a cero.";
            }
        }
        return null;
    }

    public RegistroDonacionRequest toRequest() {
        String descripcion = descripcionGeneral == null || descripcionGeneral.isBlank()
                ? "Ingreso en depósito" : descripcionGeneral.trim();
        return new RegistroDonacionRequest(donanteId, descripcion,
                bienesCargados().stream().map(BienForm::toRequest).toList());
    }

    // Descarta filas que llegaron vacías
    private List<BienForm> bienesCargados() {
        return bienes.stream().filter(Objects::nonNull).toList();
    }


}
