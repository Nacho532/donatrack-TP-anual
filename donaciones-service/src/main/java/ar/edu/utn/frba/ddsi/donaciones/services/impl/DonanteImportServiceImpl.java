package ar.edu.utn.frba.ddsi.donaciones.services.impl;


import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonante;
import ar.edu.utn.frba.ddsi.donaciones.dto.FilaOmitida;
import ar.edu.utn.frba.ddsi.donaciones.dto.ImportacionDonantesResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donanteFactory.DonanteFactory;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorImportacionDonante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroDonante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteImportService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
@Service
public class DonanteImportServiceImpl implements DonanteImportService {

    /** Cada cuántas filas se vacía el contexto de persistencia para que la importación no se degrade. */
    private static final int FILAS_POR_LOTE = 500;
    private static final int COLUMNAS_ESPERADAS = 6;

    /** Tope de errores que se devuelven: un archivo mal armado de 20.000 filas no debe generar una respuesta enorme. */
    private static final int MAX_ERRORES_INFORMADOS = 100;

    /** Validación simple: algo@dominio.algo, sin espacios. */
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final DonanteRepository donanteRepository;
    private final List<ObservadorRegistroDonante> observadoresRegistro;
    private final List<ObservadorImportacionDonante> observadoresImportacion;

    @PersistenceContext
    private EntityManager entityManager;

    public DonanteImportServiceImpl(DonanteRepository donanteRepository,
                                    List<ObservadorRegistroDonante> observadoresRegistro,
                                    List<ObservadorImportacionDonante> observadoresImportacion) {
        this.donanteRepository = donanteRepository;
        this.observadoresRegistro = observadoresRegistro;
        this.observadoresImportacion = observadoresImportacion;
    }

    @Override
    public ImportacionDonantesResponse importarDonantes(MultipartFile file) {
        try {
            return importarDonantes(file.getInputStream());
        } catch (IOException e) {
            throw new BusinessException("No se pudo leer el archivo.");
        }
    }

    @Override
    public ImportacionDonantesResponse importarDonantes(java.io.InputStream contenido) {
        long startTime = System.currentTimeMillis();
        UUID importacionId = UUID.randomUUID(); // mismo id para todas las filas de este archivo
        long creados = 0;
        long actualizados = 0;
        long omitidas = 0;
        List<FilaOmitida> errores = new ArrayList<>();
        long numeroFila = 1; // el encabezado es la fila 1, como en Excel

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(contenido, StandardCharsets.UTF_8))) {
            String line;
            boolean esCabecera = true;
            String separador = ",";
            long filasLeidas = 0;

            while ((line = reader.readLine()) != null) {
                if (!esCabecera) {
                    numeroFila++;
                }
                if (esCabecera) {
                    esCabecera = false;
                    // Excel con configuración regional de Argentina guarda los CSV separados por ";"
                    separador = line.contains(";") ? ";" : ",";
                    continue;
                }


                if (++filasLeidas % FILAS_POR_LOTE == 0) {
                    entityManager.clear();
                }

                if (line.trim().isEmpty()) {
                    omitidas++; // se cuenta pero no se lista: Excel suele dejar líneas vacías al final
                    continue;
                }

                // El -1 conserva las columnas vacías del final (por ejemplo, un teléfono vacío)
                String[] campos = line.split(separador, -1);
                if (campos.length < COLUMNAS_ESPERADAS) {
                    omitidas++;
                    registrar(errores, numeroFila, "Faltan columnas: se esperaban " + COLUMNAS_ESPERADAS
                            + " y hay " + campos.length + ". Revisá el separador (coma o punto y coma).");
                    continue;
                }

                try {
                    String tipoPersonaStr = campos[0].trim();
                    String tipoDocStr = campos[1].trim();
                    String documento = campos[2].trim();
                    String nombreOrRazonSocial = campos[3].trim();
                    String email = campos[4].trim();
                    String telefono = campos[5].trim();

                    // Email obligatorio según la consigna: sin él, el donante no puede recibir avisos ni credenciales
                    String faltantes = faltantes(documento, nombreOrRazonSocial, email);
                    if (faltantes != null) {
                        omitidas++;
                        registrar(errores, numeroFila, "Falta " + faltantes + ".");
                        continue;
                    }

                    TipoPersona tipoPersona = parsear(TipoPersona.class, tipoPersonaStr);
                    if (tipoPersona == null) {
                        omitidas++;
                        registrar(errores, numeroFila, "TipoPersona inválido: '" + tipoPersonaStr + "' (tiene que ser HUMANA o JURIDICA).");
                        continue;
                    }
                    TipoDocumento tipoDoc = parsear(TipoDocumento.class, tipoDocStr);
                    if (tipoDoc == null) {
                        omitidas++;
                        registrar(errores, numeroFila, "TipoDoc inválido: '" + tipoDocStr + "' (tiene que ser DNI o CUIT).");
                        continue;
                    }
                    if (!EMAIL.matcher(email).matches()) {
                        omitidas++;
                        registrar(errores, numeroFila, "Email inválido: '" + email + "'.");
                        continue;
                    }

                    Optional<PersonaDonante> donanteExistente = donanteRepository.findByIdentificacion(tipoPersona, tipoDoc, documento);

                    if (donanteExistente.isPresent()) {
                        PersonaDonante donante = donanteExistente.get();
                        donante.setDocumento(documento);

                        if (tipoPersona == TipoPersona.HUMANA) {
                            donante.setNombre(nombreOrRazonSocial);
                        } else {
                            donante.setRazonSocial(nombreOrRazonSocial);
                        }

                        donante.agregarMedio(new MedioDeContacto(TipoMedioDeContacto.EMAIL, email));
                        if (!telefono.isEmpty()) {
                            donante.agregarMedio(new MedioDeContacto(TipoMedioDeContacto.TELEFONO, telefono));
                        }

                        avisar(donanteRepository.save(donante), email, importacionId);
                        actualizados++;
                    } else {
                        MedioDeContacto medioPredeterminado = new MedioDeContacto(TipoMedioDeContacto.EMAIL, email);
                        List<MedioDeContacto> mediosDeContacto = new ArrayList<>();
                        mediosDeContacto.add(medioPredeterminado);

                        if (!telefono.isEmpty()) {
                            mediosDeContacto.add(new MedioDeContacto(TipoMedioDeContacto.TELEFONO, telefono));
                        }

                        DatosRecibidosDonante dto = new DatosRecibidosDonante(
                                tipoPersona == TipoPersona.HUMANA ? nombreOrRazonSocial : null,
                                null,
                                documento,
                                null,
                                tipoDoc,
                                null,
                                tipoPersona == TipoPersona.JURIDICA ? nombreOrRazonSocial : null,
                                tipoPersona,
                                null,
                                mediosDeContacto,
                                medioPredeterminado,
                                null,
                                null,
                                null,
                                null
                        );

                        PersonaDonante nuevoDonante = DonanteFactory.crearNuevoDonante(dto);
                        avisar(donanteRepository.save(nuevoDonante), email, importacionId);
                        creados++;
                    }
                } catch (Exception e) {
                    // Si falla una línea puntual, la contamos como omitida y seguimos procesando el resto
                    omitidas++;
                    registrar(errores, numeroFila, "No se pudo guardar: " + resumir(e.getMessage()));
                }
            }
        } catch (Exception e) {
            throw new BusinessException("Error crítico al procesar el archivo CSV: " + e.getMessage());
        }

        long endTime = System.currentTimeMillis();
        long tiempoProcesamiento = endTime - startTime;

        return new ImportacionDonantesResponse(creados, actualizados, omitidas, tiempoProcesamiento, errores);
    }

    /**
     * Después de guardar cada fila: publica los contactos (para que notificaciones conozca al donante)
     * y, si todavía no tiene cuenta, pide que se la creen (authentication-service, por RabbitMQ).
     */
    private void avisar(PersonaDonante donante, String email, UUID importacionId) {
        observadoresRegistro.forEach(o -> o.donanteRegistrado(donante));
        if (donante.getUsuarioId() == null) {
            observadoresImportacion.forEach(o -> o.donanteImportadoSinCuenta(donante, email, importacionId));
        }
    }

    private static void registrar(List<FilaOmitida> errores, long fila, String motivo) {
        if (errores.size() < MAX_ERRORES_INFORMADOS) {
            errores.add(new FilaOmitida(fila, motivo));
        }
    }

    /** Campos obligatorios vacíos, en texto ("el documento y el email"), o null si están todos. */
    private static String faltantes(String documento, String nombre, String email) {
        List<String> faltan = new ArrayList<>();
        if (documento.isEmpty()) faltan.add("el documento");
        if (nombre.isEmpty()) faltan.add("el nombre o razón social");
        if (email.isEmpty()) faltan.add("el email");
        if (faltan.isEmpty()) return null;
        if (faltan.size() == 1) return faltan.get(0);
        return String.join(", ", faltan.subList(0, faltan.size() - 1)) + " y " + faltan.get(faltan.size() - 1);
    }

    /** Valor del enum ignorando mayúsculas y espacios, o null si no existe. */
    private static <E extends Enum<E>> E parsear(Class<E> tipo, String valor) {
        try {
            return Enum.valueOf(tipo, valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String resumir(String mensaje) {
        if (mensaje == null) return "error inesperado.";
        return mensaje.length() > 150 ? mensaje.substring(0, 150) + "…" : mensaje;
    }
}
