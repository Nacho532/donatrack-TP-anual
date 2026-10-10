package ar.edu.utn.frba.ddsi.clienteliviano.dto;

public record DonacionAEntregarDTO(
        Long donacionId,
        Long entidadBeneficiariaId,
        String direccionDestino,
        String subcategoria,
        double cantidad
) {
    // "30 Sillas" en vez de "30.0 Sillas"
    public String descripcionCarga() {
        String numero = cantidad == Math.floor(cantidad) ? String.valueOf((long) cantidad) : String.valueOf(cantidad);
        return numero + " " + subcategoria;
    }
}
