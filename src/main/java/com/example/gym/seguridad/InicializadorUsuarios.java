package com.example.gym.seguridad;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.gym.modelo.Usuario;
import com.example.gym.repositorio.UsuarioRepositorio;

@Component
public class InicializadorUsuarios implements CommandLineRunner {

    private static final Logger registro =
            LoggerFactory.getLogger(InicializadorUsuarios.class);

    private final UsuarioRepositorio usuarioRepo;
    private final PasswordEncoder codificador;
    private final String claveInicial;

    public InicializadorUsuarios(UsuarioRepositorio usuarioRepo,
                                 PasswordEncoder codificador,
                                 @Value("${gimnasio.clave-inicial:fitlife123}") String claveInicial) {
        this.usuarioRepo = usuarioRepo;
        this.codificador = codificador;
        this.claveInicial = claveInicial;
    }

    @Override
    public void run(String... args) {
        try {
            encriptarClavesEnTextoPlano();

            crearSiNoExiste("admin", "admin@fitlife.com", "Administrador");
            crearSiNoExiste("entrenador", "entrenador@fitlife.com", "Entrenador");
            crearSiNoExiste("cliente", "cliente@fitlife.com", "Cliente");

        } catch (Exception e) {
            registro.warn("No se pudieron preparar los usuarios iniciales: {}",
                    e.getMessage());
        }
    }

    private void encriptarClavesEnTextoPlano() {
        for (Usuario u : usuarioRepo.findAll()) {
            String clave = u.getContrasena();

            if (clave != null && !clave.startsWith("$2")) {
                u.setContrasena(codificador.encode(clave));
                usuarioRepo.save(u);
            }
        }
    }

    private void crearSiNoExiste(String nombre, String correo, String rol) {
        if (usuarioRepo.findByNombreUsuario(nombre).isPresent()) {
            return;
        }

        Usuario u = new Usuario();
        u.setNombreUsuario(nombre);
        u.setCorreo(correo);
        u.setRol(rol);
        u.setContrasena(codificador.encode(claveInicial));

        usuarioRepo.save(u);
    }
}