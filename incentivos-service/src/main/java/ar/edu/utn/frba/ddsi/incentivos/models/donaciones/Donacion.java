package ar.edu.utn.frba.ddsi.incentivos.models.donaciones;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Donacion {

    @Id
    private UUID id;


    private UUID donanteId;
    private int cantidadBienes;
    private String categoria;
    private LocalDate fecha;
}
