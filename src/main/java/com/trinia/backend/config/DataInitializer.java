package com.trinia.backend.config;

import com.trinia.backend.model.Mesa;
import com.trinia.backend.model.Usuario;
import com.trinia.backend.repository.MesaRepository;
import com.trinia.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final MesaRepository mesaRepository;

    public DataInitializer(UsuarioRepository usuarioRepository, MesaRepository mesaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.mesaRepository = mesaRepository;
    }

    @Override
    public void run(String... args) {
        // 1. Si no existe ningún usuario llamado "admin", lo creamos por defecto
        boolean existeAdmin = usuarioRepository.findAll().stream()
                .anyMatch(u -> "admin".equalsIgnoreCase(u.getNombre()));

        if (!existeAdmin) {
            Usuario admin = new Usuario();
            admin.setDni("00000000A");
            admin.setNombre("Admin");
            admin.setRol("ADMINISTRADOR");
            usuarioRepository.save(admin);
            System.out.println("✅ Usuario inicial 'Admin' creado correctamente (PIN: 1234).");
        }


        // 2. Si no existe ninguna mesa, creamos "Barra" para empezar a trabajar
        if (mesaRepository.count() == 0) {
            Mesa barra = new Mesa();
            barra.setNombre("Barra");
            barra.setZona("Barra");
            mesaRepository.save(barra);
        }
    }
}
