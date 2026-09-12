package ar.edu.utn.frba.ddsi.incentivos.models.donaciones;

import jakarta.persistence.*;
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
@Table(name = "donacion")
public class Donacion {

    @Id
    private UUID id;

    @Column(name = "donante_id",nullable = false)
    private UUID donanteId;

    @Column(name = "cantidad_bienes",nullable = false)
    private int cantidadBienes;

    @Column(name = "categoria",nullable = false)
    private String categoria;

    @Column(name = "fecha",nullable = false)
    private LocalDate fecha;
}
