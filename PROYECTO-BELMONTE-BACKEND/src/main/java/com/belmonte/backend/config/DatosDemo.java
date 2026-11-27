package com.belmonte.backend.config;

import com.belmonte.backend.usuarios.repository.UsuarioRepository;
import com.belmonte.backend.usuarios.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Cuentas demo equivalentes a las de la app Kotlin.
 * Solo se crean si el correo no existe, así que se puede reiniciar sin duplicar datos.
 */
@Component
@ConditionalOnProperty(name = "app.datos-demo", havingValue = "true", matchIfMissing = true)
public class DatosDemo implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final UsuarioService usuarioService;

    public DatosDemo(UsuarioRepository usuarios, UsuarioService usuarioService) {
        this.usuarios = usuarios;
        this.usuarioService = usuarioService;
    }

    @Override
    public void run(String... args) {
        crear("Administrador", "Belmonte", "admin@gmail.com", "Admin2026", "ADMINISTRADOR");
        crear("Pasajero", "Demo", "pasajero@gmail.com", "Pasajero123", "PASAJERO");
        crear("Dennis", "Conductor", "dennis@gmail.com", "Dennis2026", "CONDUCTOR");
        crear("Boris", "Conductor", "boris@gmail.com", "Boris2026", "CONDUCTOR");
    }

    private void crear(String nombre, String apellido, String correo, String password, String rol) {
        if (!usuarios.existsByCorreo(correo)) {
            usuarioService.crearConPerfil(nombre, apellido, correo, password, rol);
        }
    }
}
