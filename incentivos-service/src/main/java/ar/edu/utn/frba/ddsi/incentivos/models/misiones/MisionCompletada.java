package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@AllArgsConstructor
@Builder
public class MisionCompletada {
    private String nombre;
    private UUID donorId;
    private Long missionId;
    private LocalDate completedAt;
}