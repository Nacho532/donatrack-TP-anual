package ar.edu.utn.frba.ddsi.ssr.dto.response;

/** Uno de los tres primeros del último ranking mensual, con su categoría (visible públicamente junto al nombre). */
public record DonanteDestacado(int posicion, String nombre, String categoria, int misionesCumplidas) {

    public String misionesTexto() {
        return misionesCumplidas + (misionesCumplidas == 1 ? " misión cumplida" : " misiones cumplidas");
    }
}
