package ar.edu.utn.frba.ddsi.ssr.storage;

import ar.edu.utn.frba.ddsi.ssr.exceptions.FotoInvalidaException;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

/**
 * Almacenamiento de las fotos que se suben desde el SSR (bienes de una donación, recepción de una entrega).
 *
 * <p>Solo guarda y entrega archivos: no sabe a qué pertenece cada foto. El id que devuelve lo guarda el servicio
 * dueño del caso de uso (donaciones, logística) junto a su entidad, y la URL ({@code /fotos/{id}}) se arma recién
 * al mostrarla. Así se puede cambiar dónde se guardan (disco, nube) sin tocar los datos de los servicios.</p>
 *
 * <p>Los controllers dependen de esta interfaz, nunca de una implementación.</p>
 */
public interface AlmacenFotos {

    /**
     * Valida y guarda la foto.
     *
     * @return el id asignado (opaco, no adivinable) y el nombre original del archivo
     * @throws FotoInvalidaException si no es una imagen aceptada (tipo, tamaño o dimensiones)
     */
    FotoGuardada guardar(MultipartFile archivo);

    /** La foto con ese id, o vacío si no existe o el id no es válido. */
    Optional<FotoAlmacenada> leer(String id);
}
