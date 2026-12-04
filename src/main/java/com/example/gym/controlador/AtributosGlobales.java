package com.example.gym.controlador;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class AtributosGlobales {

    private Authentication sesion() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();

        if (a == null || a instanceof AnonymousAuthenticationToken || !a.isAuthenticated()) {
            return null;
        }
        return a;
    }

    private boolean tieneRol(String rol) {
        Authentication a = sesion();

        return a != null && a.getAuthorities().stream()
                .anyMatch(x -> x.getAuthority().equals("ROLE_" + rol));
    }

    @ModelAttribute("autenticado")
    public boolean autenticado() {
        return sesion() != null;
    }

    @ModelAttribute("usuarioActual")
    public String usuarioActual() {
        Authentication a = sesion();
        return a == null ? "" : a.getName();
    }

    @ModelAttribute("esAdministrador")
    public boolean esAdministrador() {
        return tieneRol("ADMINISTRADOR");
    }

    @ModelAttribute("esEntrenador")
    public boolean esEntrenador() {
        return tieneRol("ENTRENADOR");
    }

    @ModelAttribute("esCliente")
    public boolean esCliente() {
        return tieneRol("CLIENTE");
    }
}