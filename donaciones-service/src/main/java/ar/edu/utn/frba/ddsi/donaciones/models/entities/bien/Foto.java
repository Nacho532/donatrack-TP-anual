package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "foto")
public class Foto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ruta_archivo", nullable = false)
    private String rutaArchivo;

    @Column(name = "nombre")
    private String nombre;


    public Foto(String rutaArchivo, String nombre) {
        this.rutaArchivo = rutaArchivo;
        this.nombre = nombre;
    }

}

