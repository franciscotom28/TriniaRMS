package com.trinia.backend.config;

import com.trinia.backend.model.Usuario;
import com.trinia.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Component;
import java.util.prefs.Preferences;

@Component
public class SesionService {

    private static final String KEY_ULTIMO_USUARIO_ID = "ultimo_usuario_id";
    private final Preferences prefs = Preferences.userNodeForPackage(SesionService.class);
    private final UsuarioRepository usuarioRepository;

    private Usuario usuarioActual;

    public SesionService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario cargarUsuarioInicial() {
        int ultimoId = prefs.getInt(KEY_ULTIMO_USUARIO_ID, -1);
        if (ultimoId != -1) {
            usuarioActual = usuarioRepository.findById(ultimoId).orElse(null);
        }
        if (usuarioActual == null) {
            usuarioActual = usuarioRepository.findAll().stream()
                    .filter(u -> "admin".equalsIgnoreCase(u.getNombre()))
                    .findFirst()
                    .orElse(null);
        }
        return usuarioActual;
    }

    public void setUsuarioActual(Usuario usuario) {
        this.usuarioActual = usuario;
        if (usuario != null && usuario.getIdUser() != null) {
            prefs.putInt(KEY_ULTIMO_USUARIO_ID, usuario.getIdUser());
        }
    }

    public Usuario getUsuarioActual() {
        if (usuarioActual == null) {
            cargarUsuarioInicial();
        }
        return usuarioActual;
    }
}
