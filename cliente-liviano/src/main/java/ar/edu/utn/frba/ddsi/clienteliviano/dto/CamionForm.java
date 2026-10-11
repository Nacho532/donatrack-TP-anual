package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class CamionForm {

    private String patente;
    private Double capacidadCarga;
    private Double capacidadVolumen;
    private Double altura;

    public static CamionForm desde(CamionDTO camion) {
        CamionForm form = new CamionForm();
        form.patente = camion.patente();
        form.capacidadCarga = camion.capacidadCarga();
        form.capacidadVolumen = camion.capacidadVolumen();
        form.altura = camion.altura();
        return form;
    }

    public String validar() {
        if (patente == null || patente.isBlank()) {
            return "Ingresá la patente.";
        }
        if (!positivo(capacidadCarga) || !positivo(capacidadVolumen) || !positivo(altura)) {
            return "La capacidad de carga, el volumen y la altura deben ser mayores a cero.";
        }
        return null;
    }

    public CamionRequest toRequest() {
        return new CamionRequest(patente.trim(), capacidadVolumen, altura, capacidadCarga);
    }

    private static boolean positivo(Double valor) {
        return valor != null && valor > 0;
    }
}