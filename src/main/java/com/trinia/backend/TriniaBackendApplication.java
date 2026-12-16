package com.trinia.backend;

import com.trinia.backend.pos.panelPrincipal.TriniaPOS;
import java.awt.EventQueue;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class TriniaBackendApplication {

    public static void main(String[] args) {
        // 1. Opcional: fuerza escala 1:1 para que Windows no recorte los botones de abajo
        System.setProperty("sun.java2d.uiScale", "1.0");

        // 2. Arranca Spring Boot en modo gráfico (headless = false)
        // Aquí Spring ejecuta createDatabaseIfNotExist=true y crea las tablas con Hibernate
        ConfigurableApplicationContext context = new SpringApplicationBuilder(TriniaBackendApplication.class)
                .headless(false)
                .run(args);

        // 3. Lanza la interfaz gráfica TriniaPOS en el hilo de eventos de Swing
        EventQueue.invokeLater(() -> {
            TriniaPOS pos = context.getBean(TriniaPOS.class);
            pos.setVisible(true);
        });
    }
}
