package ar.edu.utn.frba.ddsi.donaciones.services.asignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
@Order(1)
public class CompatibilidadSemantica implements AlgoritmoAsignacion{

    @Value("${asignacion.pesos.textual:0.40}")
    private double pesoTextual;

    @Value("${asignacion.pesos.volumen:0.40}")
    private double pesoVolumen;

    @Value("${asignacion.pesos.tipo:0.20}")
    private double pesoTipo;

    @Override
    public String nombre() {
        return "Compatibilidad semántica";
    }

    @Override
    public double puntuar(DonacionIndependiente donacion, Necesidad necesidad) {

        String descDonacion = donacion.getSubcategoria().getDescripcion();
        double cantDonacion = donacion.getCantidadTotal();

        String descNecesidad = necesidad.getDescripcion();
        // Lo que todavía le falta: una necesidad parcialmente satisfecha no pide de nuevo el total
        double requerida = necesidad.getCantidadRequerida().getValor().doubleValue();
        double recibida = necesidad.getCantidadRecibida() == null || necesidad.getCantidadRecibida().getValor() == null
                ? 0.0 : necesidad.getCantidadRecibida().getValor().doubleValue();
        double cantNecesidad = Math.max(requerida - recibida, 0.0);

        double x1 = calcularSimilitudTextual(descDonacion, descNecesidad);
        double x2 = calcularCoberturaVolumen(cantDonacion, cantNecesidad);
        double x3 = (necesidad.getTipo() == TipoNecesidad.EXTRAORDINARIA) ? 1.0 : 0.5;

        return (pesoTextual * x1 * x1) + (pesoVolumen * x2) + (pesoTipo * x3);
    }


    private double calcularSimilitudTextual(String descDonacion, String descNecesidad) {
        if (descDonacion == null) descDonacion = "";
        if (descNecesidad == null) descNecesidad = "";

        int maxLongitud = Math.max(descDonacion.length(), descNecesidad.length());
        if (maxLongitud == 0) return 1.0;

        int distancia = LevenshteinDistance(descDonacion.toLowerCase(), descNecesidad.toLowerCase());

        return 1.0 - ((double) distancia / maxLongitud);
    }

    private int  LevenshteinDistance(String s1, String s2){
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];

        for (int i = 0; i <= s1.length(); i++) {
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    int cost = (s1.charAt(i - 1) == s2.charAt(j - 1)) ? 0 : 1;
                    dp[i][j] = Math.min(
                            Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                            dp[i - 1][j - 1] + cost
                    );
                }
            }
        }
        return dp[s1.length()][s2.length()];

    }


    private double calcularCoberturaVolumen(double cantDonada, double cantidadRequerida) {
        if (cantidadRequerida <= 0) return 0.0;

        double ratio = cantDonada / cantidadRequerida;

        return (ratio <= 1.0) ? ratio : (1.0 / ratio);
    }



}