package ar.edu.utn.frba.ddsi.donaciones.models.entities.services;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;
import ar.edu.utn.frba.ddsi.common.domain.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.domain.TipoMedioDeContacto;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class ProcesadorCVService {
    public List<PersonaDonante> procesar(InputStream inputStream) {
        List<PersonaDonante> donantes = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String linea;
            reader.readLine(); // Evito la primera linea - encabezado
            while ((linea = reader.readLine()) != null) {
                if (linea.isBlank()) continue;
                String[] partes = linea.split(",");
                // Validación básica
                if (partes.length < 6) continue;
                String tipoPersonaStr = partes[0].trim();
                //String tipoDoc = partes[1];
                String documento = partes[2].trim();
                String nombre = partes[3].trim();
                String email = partes[4].trim();
                String telefono = partes[5];
                PersonaDonante donante;
                if ("HUMANA".equalsIgnoreCase(tipoPersonaStr)) {
                    donante = new PersonaDonante();
                    donante.setNombre(nombre);
                    donante.setTipoPersona(TipoPersona.HUMANA);
                }else if ("JURIDICA".equalsIgnoreCase(tipoPersonaStr)) {
                    donante = new PersonaDonante();
                    donante.setRazonSocial(nombre);
                    donante.setTipoPersona(TipoPersona.JURIDICA);
                }else{
                    continue;
                }
                donante.setDocumento(documento);
                donante.setCorreoElectronico(email);
                if (telefono != null && !telefono.isBlank()) {
                    donante.agregarMedio(
                            new MedioDeContacto(TipoMedioDeContacto.TELEFONO, telefono.trim())
                    );
                }
                donantes.add(donante);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error procesando CSV", e);
        }
        return donantes;
    }
}