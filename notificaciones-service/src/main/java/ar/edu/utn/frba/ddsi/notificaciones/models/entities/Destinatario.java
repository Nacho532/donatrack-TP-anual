package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Un punto de contacto de alguien a quien notificamos.
 *
 * <p>La identidad de negocio es (tipo, idExterno): el mismo donante o entidad beneficiaria puede
 * tener varios contactos (por ejemplo, una entidad con varios representantes). El id propio es
 * un surrogate generado por la base.</p>
 *
 * <p>Los contactos que se reemplazan no se borran: se desactivan, porque las notificaciones
 * ya enviadas los referencian y su historial tiene que seguir siendo consultable.</p>
 */
@Getter
@Entity
@Table(
    name = "destinatario",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_destinatario_contacto",
        columnNames = {"tipo", "id_externo", "medio", "contacto"}),
    indexes = @Index(name = "idx_destinatario_tipo_id_externo", columnList = "tipo, id_externo"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Destinatario {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipo", nullable = false, length = 30)
  private TipoDestinatario tipo;

  @Column(name = "id_externo", nullable = false)
  private Long idExterno;

  @Enumerated(EnumType.STRING)
  @Column(name = "medio", nullable = false, length = 20)
  private TipoMedioDeContacto medio;

  @Column(name = "contacto", nullable = false)
  private String contacto;

  @Column(name = "activo", nullable = false)
  private boolean activo;

  public Destinatario(TipoDestinatario tipo, Long idExterno, MedioDeContacto medioDeContacto) {
    if (tipo == null) {
      throw new DatoInvalidoException("El tipo de destinatario es obligatorio.");
    }
    if (idExterno == null) {
      throw new DatoInvalidoException("El id del destinatario es obligatorio.");
    }
    if (medioDeContacto == null || medioDeContacto.getMedio() == null) {
      throw new DatoInvalidoException("El medio de contacto es obligatorio.");
    }
    if (medioDeContacto.getContacto() == null || medioDeContacto.getContacto().isBlank()) {
      throw new DatoInvalidoException("El contacto (mail o teléfono) es obligatorio.");
    }
    this.tipo = tipo;
    this.idExterno = idExterno;
    this.medio = medioDeContacto.getMedio();
    this.contacto = medioDeContacto.getContacto().trim();
    this.activo = true;
  }

  /** Reconstruye el value object compartido sin persistirlo directamente. */
  public MedioDeContacto getMedioDeContacto() {
    return new MedioDeContacto(this.medio, this.contacto);
  }

  public boolean tieneContacto(MedioDeContacto otro) {
    return otro != null
        && this.medio == otro.getMedio()
        && otro.getContacto() != null
        && this.contacto.equalsIgnoreCase(otro.getContacto().trim());
  }

  public void activar() {
    this.activo = true;
  }

  public void desactivar() {
    this.activo = false;
  }
}
