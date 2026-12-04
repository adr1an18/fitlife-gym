package com.example.gym.controlador;

import java.security.Principal;
import java.util.Objects;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.gym.modelo.Cliente;
import com.example.gym.modelo.Usuario;
import com.example.gym.repositorio.ClienteRepositorio;
import com.example.gym.repositorio.UsuarioRepositorio;

@ControllerAdvice
public class DatosUsuarioGlobal {

    private final UsuarioRepositorio usuarioRepo;
    private final ClienteRepositorio clienteRepo;

    public DatosUsuarioGlobal(UsuarioRepositorio usuarioRepo, ClienteRepositorio clienteRepo) {
        this.usuarioRepo = usuarioRepo;
        this.clienteRepo = clienteRepo;
    }

    @ModelAttribute("clienteActual")
    public Cliente obtenerClienteActual(Principal principal) {
        if (principal == null) {
            return null;
        }

        Usuario usuario = usuarioRepo.findAll().stream()
                .filter(u -> u.getNombreUsuario() != null
                        && u.getNombreUsuario().equalsIgnoreCase(principal.getName()))
                .findFirst()
                .orElse(null);

        if (usuario == null || usuario.getIdCliente() == null) {
            return null;
        }

        Integer idCliente = usuario.getIdCliente();
        return clienteRepo.findAll().stream()
                .filter(c -> Objects.equals(c.getId(), idCliente))
                .findFirst()
                .orElse(null);
    }

    @ModelAttribute("nombreMostrar")
    public String obtenerNombreMostrar(Principal principal) {
        if (principal == null) {
            return null;
        }
        Cliente cliente = obtenerClienteActual(principal);
        if (cliente != null) {
            return cliente.getNombres() + " " + cliente.getApellidos();
        }
        return principal.getName();
    }
}