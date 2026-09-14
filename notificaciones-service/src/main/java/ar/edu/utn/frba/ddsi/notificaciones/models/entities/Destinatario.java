package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "destinatario")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Destinatario {

    @Id
    private Long id; // sin @GeneratedValue: el id lo asigna quien crea al destinatario, no nosotros

    @Enumerated(EnumType.STRING)
    @Column(name = "medio", nullable = false)
    private TipoMedioDeContacto medio;

    @Column(name = "contacto", nullable = false)
    private String contacto;

    public Destinatario(Long id, MedioDeContacto medioDeContacto) {
        this.id = id;
        this.medio = medioDeContacto.getMedio();
        this.contacto = medioDeContacto.getContacto();
    }

    // Reconstruye el value object compartido sin persistirlo directamente.
    public MedioDeContacto getMedioDeContacto() {
        return new MedioDeContacto(this.medio, this.contacto);
    }
}