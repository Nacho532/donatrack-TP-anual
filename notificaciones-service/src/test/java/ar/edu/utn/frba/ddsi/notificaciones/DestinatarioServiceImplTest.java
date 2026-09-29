package ar.edu.utn.frba.ddsi.notificaciones;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.dto.ContactoDto;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.DestinatarioRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.impl.DestinatarioServiceImpl;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class DestinatarioServiceImplTest {

  @Mock DestinatarioRepository repository;

  private DestinatarioServiceImpl service;

  @BeforeEach
  void setUp() {
    service = new DestinatarioServiceImpl(repository);
  }

  private static Destinatario email(String mail) {
    return new Destinatario(TipoDestinatario.ENTIDAD_BENEFICIARIA, 7L,
        new MedioDeContacto(TipoMedioDeContacto.EMAIL, mail));
  }

  @Test
  void reemplazarContactos_desactivaLosQueNoVienenYAgregaLosNuevos() {
    Destinatario viejo = email("viejo@entidad.org");
    Destinatario sigue = email("sigue@entidad.org");
    when(repository.findByTipoAndIdExterno(TipoDestinatario.ENTIDAD_BENEFICIARIA, 7L))
        .thenReturn(List.of(viejo, sigue));

    service.reemplazarContactos(TipoDestinatario.ENTIDAD_BENEFICIARIA, 7L, List.of(
        new ContactoDto(TipoMedioDeContacto.EMAIL, "sigue@entidad.org"),
        new ContactoDto(TipoMedioDeContacto.EMAIL, "nuevo@entidad.org")));

    assertFalse(viejo.isActivo());
    assertTrue(sigue.isActivo());
    ArgumentCaptor<Destinatario> captor = ArgumentCaptor.forClass(Destinatario.class);
    verify(repository).save(captor.capture());
    assertTrue(captor.getValue().getContacto().equals("nuevo@entidad.org"));
  }

  @Test
  void reemplazarContactos_mismoPedidoDosVeces_noDuplica() {
    Destinatario existente = email("rep@entidad.org");
    when(repository.findByTipoAndIdExterno(TipoDestinatario.ENTIDAD_BENEFICIARIA, 7L))
        .thenReturn(List.of(existente));

    service.reemplazarContactos(TipoDestinatario.ENTIDAD_BENEFICIARIA, 7L,
        List.of(new ContactoDto(TipoMedioDeContacto.EMAIL, "rep@entidad.org")));

    verify(repository, never()).save(any());
    assertTrue(existente.isActivo());
  }

  @Test
  void reemplazarContactos_reactivaUnContactoQueHabiaSidoDadoDeBaja() {
    Destinatario dadoDeBaja = email("rep@entidad.org");
    dadoDeBaja.desactivar();
    when(repository.findByTipoAndIdExterno(TipoDestinatario.ENTIDAD_BENEFICIARIA, 7L))
        .thenReturn(List.of(dadoDeBaja));

    service.reemplazarContactos(TipoDestinatario.ENTIDAD_BENEFICIARIA, 7L,
        List.of(new ContactoDto(TipoMedioDeContacto.EMAIL, "rep@entidad.org")));

    assertTrue(dadoDeBaja.isActivo());
  }

  @Test
  void obtener_sinContactosActivos_lanzaNoEncontrado() {
    when(repository.findByTipoAndIdExternoAndActivoTrue(TipoDestinatario.DONANTE, 5L)).thenReturn(List.of());

    assertThrows(RecursoNoEncontradoException.class, () -> service.obtener(TipoDestinatario.DONANTE, 5L));
  }
}
