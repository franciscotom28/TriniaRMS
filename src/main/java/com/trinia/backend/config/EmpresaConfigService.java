package com.trinia.backend.config;

import org.springframework.stereotype.Service;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

@Service
public class EmpresaConfigService {

    private static final String ARCHIVO_CONFIG = "empresa.properties";

    public Properties cargarDatos() {
        Properties props = new Properties();
        File archivo = new File(ARCHIVO_CONFIG);

        if (archivo.exists()) {
            try (InputStreamReader reader = new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8)) {
                props.load(reader);
            } catch (IOException e) {
                System.err.println("Error al leer empresa.properties: " + e.getMessage());
            }
        }
        return props;
    }

    public void guardarDatos(String nombreComercial, String razonSocial, String cif,
                             String telefono, String direccion, String cp,
                             String poblacion, String pieTicket) throws IOException {
        Properties props = new Properties();
        props.setProperty("empresa.nombreComercial", nombreComercial != null ? nombreComercial.trim() : "");
        props.setProperty("empresa.razonSocial", razonSocial != null ? razonSocial.trim() : "");
        props.setProperty("empresa.cif", cif != null ? cif.trim().toUpperCase() : "");
        props.setProperty("empresa.telefono", telefono != null ? telefono.trim() : "");
        props.setProperty("empresa.direccion", direccion != null ? direccion.trim() : "");
        props.setProperty("empresa.cp", cp != null ? cp.trim() : "");
        props.setProperty("empresa.poblacion", poblacion != null ? poblacion.trim() : "");
        props.setProperty("empresa.pieTicket", pieTicket != null && !pieTicket.isBlank() ? pieTicket.trim() : "¡Gracias por su visita!");

        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(ARCHIVO_CONFIG), StandardCharsets.UTF_8)) {
            props.store(writer, "Datos de configuracion de la empresa - TriniaRMS");
        }
    }
}
