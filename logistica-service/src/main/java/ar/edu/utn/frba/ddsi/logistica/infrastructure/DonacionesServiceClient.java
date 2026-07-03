package ar.edu.utn.frba.ddsi.logistica.infrastructure;

public interface DonacionesServiceClient {
    void marcarListaParaEntregar(Long donacionId);
    void marcarEntregada(Long donacionId);
    void marcarEntregaFallida(Long donacionId, String motivo);
}
