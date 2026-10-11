package ar.edu.utn.frba.ddsi.clienteliviano.dto;

public record DonanteDTO(Long id, String nombre, String documento, String direccion, String tipoPersona) {
    public String tipoLegible() {
        return "JURIDICA".equals(tipoPersona) ? "Persona jurídica" : "Persona humana";
    }
}
