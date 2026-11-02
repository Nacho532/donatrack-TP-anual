package ar.edu.utn.frba.ddsi.ssr.dto.response;

/** Un renglón del ranking mensual de incentivos-service. */
public record PosicionRanking(
        int posicion,
        Long donanteId,
        String nombre,
        int misionesCumplidas
) {

    /** "1 misión" / "3 misiones". */
    public String misionesTexto() {
        return misionesCumplidas + (misionesCumplidas == 1 ? " misión" : " misiones");
    }
}
