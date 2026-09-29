package ar.edu.utn.frba.ddsi.notificaciones;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.edu.utn.frba.ddsi.notificaciones.controllers.DestinatarioController;
import ar.edu.utn.frba.ddsi.notificaciones.controllers.GlobalExceptionHandler;
import ar.edu.utn.frba.ddsi.notificaciones.controllers.NotificacionController;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.services.DestinatarioService;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Contrato HTTP: códigos de estado y mensajes de error, sin levantar Spring completo. */
@ExtendWith(MockitoExtension.class)
public class ControladoresTest {

  @Mock NotificacionService notificacionService;
  @Mock DestinatarioService destinatarioService;

  private MockMvc mvc;

  @BeforeEach
  void setUp() {
    mvc = MockMvcBuilders
        .standaloneSetup(new NotificacionController(notificacionService), new DestinatarioController(destinatarioService))
        .setControllerAdvice(new GlobalExceptionHandler())
        .build();
  }

  private static String json(String s) {
    return s.replace('\'', '"');
  }

  @Test
  void postNotificacion_valida_devuelve201() throws Exception {
    when(notificacionService.notificar(any())).thenReturn(List.of(new NotificacionResponse(
        "id-1", TipoDestinatario.DONANTE, 1L, "EMAIL", "ENVIADA", 1, null, LocalDateTime.now())));

    mvc.perform(post("/api/v1/notificaciones").contentType(MediaType.APPLICATION_JSON)
            .content(json("{'tipoDestinatario':'DONANTE','idDestinatario':1,'asunto':'Hola','texto':'Prueba'}")))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$[0].estado").value("ENVIADA"));
  }

  @Test
  void postNotificacion_formatoViejoDeIncentivos_seTomaComoDonante() throws Exception {
    when(notificacionService.notificar(any())).thenReturn(List.of());

    mvc.perform(post("/api/v1/notificaciones").contentType(MediaType.APPLICATION_JSON)
            .content(json("{'destinatarioId':5,'contacto':'x@y.com','medio':'EMAIL','asunto':'A','texto':'T'}")))
        .andExpect(status().isCreated());

    ArgumentCaptor<NotificacionRequest> captor = ArgumentCaptor.forClass(NotificacionRequest.class);
    verify(notificacionService).notificar(captor.capture());
    org.junit.jupiter.api.Assertions.assertEquals(TipoDestinatario.DONANTE, captor.getValue().tipoDestinatario());
    org.junit.jupiter.api.Assertions.assertEquals(5L, captor.getValue().idDestinatario());
  }

  @Test
  void postNotificacion_textoVacio_devuelve400ConElMotivo() throws Exception {
    mvc.perform(post("/api/v1/notificaciones").contentType(MediaType.APPLICATION_JSON)
            .content(json("{'tipoDestinatario':'DONANTE','idDestinatario':1,'texto':''}")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("DATO_INVALIDO"))
        .andExpect(jsonPath("$.mensaje").value("El texto del mensaje no puede estar vacío."));
  }

  @Test
  void postNotificacion_tipoInexistente_devuelve400() throws Exception {
    mvc.perform(post("/api/v1/notificaciones").contentType(MediaType.APPLICATION_JSON)
            .content(json("{'tipoDestinatario':'VECINO','idDestinatario':1,'texto':'x'}")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("DATO_INVALIDO"));
  }

  @Test
  void postNotificacion_jsonRoto_devuelve400() throws Exception {
    mvc.perform(post("/api/v1/notificaciones").contentType(MediaType.APPLICATION_JSON).content("{roto"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void postNotificacion_destinatarioSinContactos_devuelve404() throws Exception {
    when(notificacionService.notificar(any())).thenThrow(new RecursoNoEncontradoException("No hay contactos"));

    mvc.perform(post("/api/v1/notificaciones").contentType(MediaType.APPLICATION_JSON)
            .content(json("{'tipoDestinatario':'DONANTE','idDestinatario':99,'texto':'x'}")))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.codigo").value("NO_ENCONTRADO"));
  }

  @Test
  void getNotificaciones_sinParametros_devuelve400() throws Exception {
    mvc.perform(get("/api/v1/notificaciones"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void putDestinatario_tipoInvalidoEnLaUrl_devuelve400() throws Exception {
    mvc.perform(put("/api/v1/destinatarios/VECINO/1").contentType(MediaType.APPLICATION_JSON)
            .content(json("{'contactos':[{'medio':'EMAIL','contacto':'a@b.com'}]}")))
        .andExpect(status().isBadRequest());
  }

  @Test
  void putDestinatario_sinContactos_devuelve400() throws Exception {
    mvc.perform(put("/api/v1/destinatarios/DONANTE/1").contentType(MediaType.APPLICATION_JSON)
            .content(json("{'contactos':[]}")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.mensaje").value("Hay que informar al menos un contacto."));
  }

  @Test
  void putDestinatario_valido_delegaEnElServicio() throws Exception {
    mvc.perform(put("/api/v1/destinatarios/ENTIDAD_BENEFICIARIA/7").contentType(MediaType.APPLICATION_JSON)
            .content(json("{'contactos':[{'medio':'EMAIL','contacto':'rep@entidad.org'}]}")))
        .andExpect(status().isOk());

    verify(destinatarioService).reemplazarContactos(eq(TipoDestinatario.ENTIDAD_BENEFICIARIA), eq(7L), any());
  }
}
