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

    /**
     * Id del archivo en el almacenamiento de fotos (lo asigna el SSR). Se guarda una referencia y no una ruta o URL:
     * si cambia dónde se guardan las imágenes, este dato sigue sirviendo. La columna conserva su nombre original.
     */
    @Column(name = "ruta_archivo", nullable = false)
    private String archivoId;

    @Column(name = "nombre")
    private String nombre;


    public Foto(String archivoId, String nombre) {
        this.archivoId = archivoId;
        this.nombre = nombre;
    }

}

