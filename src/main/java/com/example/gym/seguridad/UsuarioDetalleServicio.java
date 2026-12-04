package com.example.gym.seguridad;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.gym.modelo.Usuario;
import com.example.gym.repositorio.UsuarioRepositorio;

@Service
public class UsuarioDetalleServicio implements UserDetailsService {

    private final UsuarioRepositorio usuarioRepo;

    public UsuarioDetalleServicio(UsuarioRepositorio usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String nombreUsuario)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepo.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario no encontrado: " + nombreUsuario));

        return User.withUsername(usuario.getNombreUsuario())
                .password(usuario.getContrasena())
                .roles(normalizarRol(usuario.getRol()))
                .build();
    }

    public static String normalizarRol(String rol) {
        String texto = rol == null ? "" : rol.trim().toUpperCase();

        if (texto.startsWith("ADMIN")) {
            return "ADMINISTRADOR";
        }
        if (texto.startsWith("ENTRENADOR")) {
            return "ENTRENADOR";
        }
        return "CLIENTE";
    }
}