package ar.edu.utn.frba.ddsi.ssr.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Formulario de una donación recibida en el depósito: el donante, una descripción general y sus bienes.
 * Sin JavaScript la cantidad de filas la maneja el servidor: arranca con 3 y "Agregar otro bien" suma una.
 */
@Getter
@Setter
@NoArgsConstructor
public class DonacionForm {

    public static final int FILAS_INICIALES = 3;
    public static final int MAX_BIENES = 30;

    private Long donanteId;
    private String descripcionGeneral;
    private List<BienForm> bienes = new ArrayList<>();

    public static DonacionForm nueva(Long donanteId) {
        DonacionForm form = new DonacionForm();
        form.setDonanteId(donanteId);
        for (int i = 0; i < FILAS_INICIALES; i++) {
            form.getBienes().add(new BienForm());
        }
        return form;
    }

    public boolean puedeAgregarFila() {
        return bienes.size() < MAX_BIENES;
    }

    public void agregarFila() {
        if (puedeAgregarFila()) {
            bienes.add(new BienForm());
        }
    }

    /** Saca las filas vacías, así "Bien N" en los mensajes coincide con la fila N que se ve. */
    public void quitarFilasVacias() {
        bienes.removeIf(b -> b == null || b.estaVacia());
    }

    public DonacionRequest aRequest() {
        String descripcion = descripcionGeneral == null || descripcionGeneral.isBlank() ? null : descripcionGeneral.trim();
        return new DonacionRequest(donanteId, descripcion, bienes.stream().map(BienForm::aRequest).toList());
    }
}
