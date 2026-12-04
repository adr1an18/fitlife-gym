package com.example.gym.controlador;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.gym.modelo.Cliente;
import com.example.gym.modelo.Usuario;
import com.example.gym.repositorio.ClienteRepositorio;
import com.example.gym.repositorio.UsuarioRepositorio;

@Controller
public class RegistroControlador {

    private final UsuarioRepositorio usuarioRepo;
    private final ClienteRepositorio clienteRepo;
    private final PasswordEncoder encoder;

    public RegistroControlador(UsuarioRepositorio usuarioRepo,
                               ClienteRepositorio clienteRepo,
                               PasswordEncoder encoder) {
        this.usuarioRepo = usuarioRepo;
        this.clienteRepo = clienteRepo;
        this.encoder = encoder;
    }

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrarCliente(@RequestParam String nombres,
                                   @RequestParam String apellidos,
                                   @RequestParam String dni,
                                   @RequestParam String telefono,
                                   @RequestParam String correo,
                                   @RequestParam String username,
                                   @RequestParam String password,
                                   RedirectAttributes flash) {
        String dniLimpio = dni.trim();
        String userLimpio = username.trim();
        String correoLimpio = correo.trim();

        boolean dniExiste = clienteRepo.findAll().stream()
                .anyMatch(c -> c.getDni() != null && c.getDni().equals(dniLimpio));

        if (dniExiste) {
            flash.addFlashAttribute("errorRegistro", "Ese DNI ya está registrado en el sistema.");
            return "redirect:/registro";
        }

        boolean usuarioExiste = usuarioRepo.findAll().stream()
                .anyMatch(u -> u.getNombreUsuario() != null && u.getNombreUsuario().equalsIgnoreCase(userLimpio));

        if (usuarioExiste) {
            flash.addFlashAttribute("errorRegistro", "Ese nombre de usuario ya existe. Elige otro.");
            return "redirect:/registro";
        }

        boolean correoExiste = usuarioRepo.findAll().stream()
                .anyMatch(u -> u.getCorreo() != null && u.getCorreo().equalsIgnoreCase(correoLimpio));

        if (correoExiste) {
            flash.addFlashAttribute("errorRegistro", "Ese correo Gmail ya está registrado. Usa otro o inicia sesión.");
            return "redirect:/registro";
        }

        Cliente cliente = new Cliente();
        cliente.setNombres(nombres.trim());
        cliente.setApellidos(apellidos.trim());
        cliente.setDni(dniLimpio);
        cliente.setTelefono(telefono.trim());
        Cliente clienteGuardado = clienteRepo.save(cliente);

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(userLimpio);
        usuario.setContrasena(encoder.encode(password));
        usuario.setRol("CLIENTE");
        usuario.setEstado(true);
        usuario.setCorreo(correoLimpio);
        usuario.setIdCliente(clienteGuardado.getId());
        usuarioRepo.save(usuario);

        flash.addFlashAttribute("exitoRegistro", "¡Cuenta creada! Inicia sesión para matricularte y pagar.");
        return "redirect:/login";
    }
}