package ar.edu.utn.frba.ddsi.incentivos.models.observers.Impl;

import ar.edu.utn.frba.ddsi.incentivos.models.observers.DatosObservador;
import ar.edu.utn.frba.ddsi.incentivos.models.observers.ObservadorInsignia;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class ObservadorN8n implements ObservadorInsignia {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String WEBHOOK_URL = "http://localhost:5678/webhook/nueva-insignia";

    @Override
    public void serNotificadoDe(DatosObservador datosObservador) {
        Map<String, Object> payload = new HashMap<>();

        payload.put("nombreDonante", datosObservador.nombreDonante());
        payload.put("misionCompletada", datosObservador.insignia().getMision().getNombre());

        try {
            restTemplate.postForEntity(WEBHOOK_URL, payload, String.class);
            System.out.println("n8n notificado: El donante " + datosObservador.nombreDonante()+ " ganó una insignia.");
        } catch (Exception e) {
            System.err.println("Fail comunicación con n8n: " + e.getMessage());
        }
    }
}