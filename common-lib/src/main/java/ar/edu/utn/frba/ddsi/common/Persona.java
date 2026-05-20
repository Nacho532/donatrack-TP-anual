package ar.edu.utn.frba.ddsi.common;

public class Persona {
    private String nombre;
    private String apellido;

    public Persona(String nombre, String apellido) {
        this.nombre = nombre;
        this.apellido = apellido;
    }

    public String nombreCompleto() {
        return nombre + " " + apellido;
    }
}
