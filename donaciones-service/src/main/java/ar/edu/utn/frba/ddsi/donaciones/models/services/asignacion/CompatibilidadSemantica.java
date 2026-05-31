package ar.edu.utn.frba.ddsi.donaciones.models.services.asignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
public class CompatibilidadSemantica implements AlgoritmoAsignacion{

    @Value("${asignacion.pesos.textual:0.40}")
    private double pesoTextual;

    @Value("${asignacion.pesos.volumen:0.40}")
    private double pesoVolumen;

    @Value("${asignacion.pesos.tipo:0.20}")
    private double pesoTipo;

    @Override
    public Map<Necesidad, Double> puntuar(DonacionIndependiente donacion, List<Necesidad> necesidades) {
        Map<Necesidad, Double> puntajes = new HashMap<>();
        
        String descDonacion = donacion.getSubcategoria().getDescripcion();
        double cantDonada = donacion.getCantidadTotal();

        for (Necesidad necesidad : necesidades) {

            double cantRequerida = necesidad.getCantidadRequerida().getValor().doubleValue();

            double x1 = calcularSimilitudTextual(descDonacion, necesidad.getDescripcion());
            double x2 = calcularCoberturaVolumen(cantDonada, cantRequerida);
            double x3 = (necesidad.getTipo() == TipoNecesidad.EXTRAORDINARIA) ? 1.0 : 0.5;

            double puntajeFinal = (pesoTextual * x1 * x1) + (pesoVolumen * x2) + (pesoTipo * x3);

            puntajes.put(necesidad, puntajeFinal);
        }

        return puntajes;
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