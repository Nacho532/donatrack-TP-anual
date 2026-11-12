package ar.edu.utn.frba.ddsi.ssr.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate limiting del inicio de sesión (E6, req. 4): como mucho N intentos fallidos por dirección IP en una ventana
 * deslizante. Frena la prueba de contraseñas por fuerza bruta. Es la segunda capa: el gateway (nginx) ya limita
 * las requests por segundo de cada IP a todo el sitio.
 *
 * <p>En memoria: alcanza para una instancia del SSR. Con varias, el contador iría a un almacenamiento compartido
 * (por ejemplo, Redis).</p>
 */
@Component
public class LimitadorDeIngresos {

    private final int maxIntentos;
    private final Duration ventana;
    private final Clock reloj;
    private final Map<String, Deque<Instant>> fallidosPorIp = new ConcurrentHashMap<>();

    @Autowired // hay dos constructores: Spring usa este (el otro es para fijar el reloj en una prueba)
    public LimitadorDeIngresos(@Value("${ssr.ingreso.max-intentos:5}") int maxIntentos,
                               @Value("${ssr.ingreso.ventana:PT5M}") Duration ventana) {
        this(maxIntentos, ventana, Clock.systemUTC());
    }

    LimitadorDeIngresos(int maxIntentos, Duration ventana, Clock reloj) {
        this.maxIntentos = maxIntentos;
        this.ventana = ventana;
        this.reloj = reloj;
    }

    /** Minutos que faltan para poder volver a intentar, o 0 si puede intentar ahora. */
    public long minutosDeEspera(String ip) {
        Deque<Instant> intentos = fallidosPorIp.get(ip);
        if (intentos == null) {
            return 0;
        }
        synchronized (intentos) {
            limpiar(intentos);
            if (intentos.size() < maxIntentos) {
                return 0;
            }
            Duration falta = Duration.between(reloj.instant(), intentos.peekFirst().plus(ventana));
            return Math.max(1, (falta.toSeconds() + 59) / 60);
        }
    }

    public void registrarFallido(String ip) {
        Deque<Instant> intentos = fallidosPorIp.computeIfAbsent(ip, k -> new ArrayDeque<>());
        synchronized (intentos) {
            limpiar(intentos);
            intentos.addLast(reloj.instant());
        }
    }

    /** Un ingreso correcto borra los fallidos de esa IP. */
    public void registrarExitoso(String ip) {
        fallidosPorIp.remove(ip);
    }

    private void limpiar(Deque<Instant> intentos) {
        Instant limite = reloj.instant().minus(ventana);
        while (!intentos.isEmpty() && intentos.peekFirst().isBefore(limite)) {
            intentos.pollFirst();
        }
    }
}
