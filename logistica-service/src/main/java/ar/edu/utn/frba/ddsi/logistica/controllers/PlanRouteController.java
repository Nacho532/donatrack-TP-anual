package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.planificador.PlanRouteWebhookPayload;
import ar.edu.utn.frba.ddsi.logistica.services.PlanificacionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;

@RestController
@RequestMapping("/logistica-service/plan-route")
public class PlanRouteController {

    private final PlanificacionService planificacionService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${route-generator.api.client-secret}")
    private String clientSecret;

    public PlanRouteController(PlanificacionService planificacionService) {
        this.planificacionService = planificacionService;
    }

    @PostMapping("/planificar")
    public ResponseEntity<String> planificar() {
        List<String> requestIds = planificacionService.planificarRutasDelDia();
        if (requestIds.isEmpty()) {
            return ResponseEntity.ok("No hay donaciones pendientes o camiones libres. Un camión con una ruta "
                    + "planificada no se vuelve a usar hasta que su chofer la inicie.");
        }
        return ResponseEntity.accepted().body("Planificacion solicitada en " + requestIds.size() + " lote(s): " + requestIds);
    }

    @PostMapping("/callback")
    public ResponseEntity<Void> recibirCallback(@RequestBody String rawBody,
                                                 @RequestHeader("X-Signature") String signature) {
        if (!firmaValida(rawBody, signature)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            PlanRouteWebhookPayload payload = objectMapper.readValue(rawBody, PlanRouteWebhookPayload.class);
            planificacionService.procesarResultadoPlanificacion(payload);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok().build();
    }

    private boolean firmaValida(String rawBody, String signatureHeader) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(clientSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(rawBody.getBytes(StandardCharsets.UTF_8));
            String esperada = "sha256=" + HexFormat.of().formatHex(hash);
            return MessageDigest.isEqual(
                    esperada.getBytes(StandardCharsets.UTF_8),
                    signatureHeader.getBytes(StandardCharsets.UTF_8)
            );
        } catch (Exception e) {
            return false;
        }
    }
}
