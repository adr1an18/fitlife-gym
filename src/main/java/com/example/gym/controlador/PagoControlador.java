package com.example.gym.controlador;

import java.security.Principal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.gym.modelo.Cliente;
import com.example.gym.modelo.Matricula;
import com.example.gym.modelo.Pago;
import com.example.gym.modelo.Plan;
import com.example.gym.modelo.Usuario;
import com.example.gym.repositorio.ClienteRepositorio;
import com.example.gym.repositorio.MatriculaRepositorio;
import com.example.gym.repositorio.PagoRepositorio;
import com.example.gym.repositorio.PlanRepositorio;
import com.example.gym.repositorio.UsuarioRepositorio;
import com.example.gym.servicio.CorreoServicio;

@Controller
@RequestMapping("/pagos")
public class PagoControlador {

    private final PagoRepositorio pagoRepo;
    private final MatriculaRepositorio matriculaRepo;
    private final ClienteRepositorio clienteRepo;
    private final PlanRepositorio planRepo;
    private final UsuarioRepositorio usuarioRepo;
    private final CorreoServicio correoServicio;

    public PagoControlador(PagoRepositorio pagoRepo,
                           MatriculaRepositorio matriculaRepo,
                           ClienteRepositorio clienteRepo,
                           PlanRepositorio planRepo,
                           UsuarioRepositorio usuarioRepo,
                           CorreoServicio correoServicio) {
        this.pagoRepo = pagoRepo;
        this.matriculaRepo = matriculaRepo;
        this.clienteRepo = clienteRepo;
        this.planRepo = planRepo;
        this.usuarioRepo = usuarioRepo;
        this.correoServicio = correoServicio;
    }

    @GetMapping
    public String listarPagos(Model model, Principal principal) {
        Map<Integer, String> nombresClientes = new HashMap<>();
        for (Cliente c : clienteRepo.findAll()) {
            nombresClientes.put(c.getId(), c.getNombres() + " " + c.getApellidos());
        }

        Map<Integer, Plan> mapaPlanes = new HashMap<>();
        for (Plan p : planRepo.findAll()) {
            mapaPlanes.put(p.getId(), p);
        }

        List<Matricula> todasMatriculas = matriculaRepo.findAll();
        Map<Integer, String> detalleMatriculas = new HashMap<>();
        for (Matricula m : todasMatriculas) {
            String cliente = nombresClientes.getOrDefault(m.getIdCliente(), "Cliente #" + m.getIdCliente());
            Plan plan = mapaPlanes.get(m.getIdPlan());
            String infoPlan = (plan != null)
                    ? plan.getNombre() + " — S/ " + plan.getPrecio()
                    : "Plan #" + m.getIdPlan();
            detalleMatriculas.put(m.getId(), "Matrícula #" + m.getId() + " | " + cliente + " (" + infoPlan + ")");
        }

        Usuario usuarioLogueado = null;
        if (principal != null) {
            usuarioLogueado = usuarioRepo.findAll().stream()
                    .filter(u -> u.getNombreUsuario() != null
                            && u.getNombreUsuario().equalsIgnoreCase(principal.getName()))
                    .findFirst()
                    .orElse(null);
        }

        List<Matricula> matriculasFiltradas = todasMatriculas;
        List<Pago> pagosFiltrados = pagoRepo.findAll();
        String correoClienteActual = "";

        if (usuarioLogueado != null && "CLIENTE".equalsIgnoreCase(usuarioLogueado.getRol())) {
            Integer idCliente = usuarioLogueado.getIdCliente();
            correoClienteActual = usuarioLogueado.getCorreo() != null ? usuarioLogueado.getCorreo() : "";

            matriculasFiltradas = todasMatriculas.stream()
                    .filter(m -> Objects.equals(m.getIdCliente(), idCliente))
                    .collect(Collectors.toList());

            Set<Integer> idsMatriculasCliente = matriculasFiltradas.stream()
                    .map(Matricula::getId)
                    .collect(Collectors.toSet());

            pagosFiltrados = pagosFiltrados.stream()
                    .filter(p -> idsMatriculasCliente.contains(p.getIdMatricula()))
                    .collect(Collectors.toList());
        }

        model.addAttribute("pago", new Pago());
        model.addAttribute("pagos", pagosFiltrados);
        model.addAttribute("matriculas", matriculasFiltradas);
        model.addAttribute("detalleMatriculas", detalleMatriculas);
        model.addAttribute("correoClienteActual", correoClienteActual);
        return "pagos";
    }

    @PostMapping("/guardar")
    public String guardarPago(@ModelAttribute Pago pago,
                              @RequestParam(defaultValue = "") String correoCliente,
                              RedirectAttributes flash) {
        String detalle = "Matrícula #" + pago.getIdMatricula();
        Matricula m = matriculaRepo.findById(pago.getIdMatricula()).orElse(null);

        if (m != null) {
            Cliente c = clienteRepo.findById(m.getIdCliente()).orElse(null);
            Plan p = planRepo.findById(m.getIdPlan()).orElse(null);
            if (p != null) {
                pago.setMonto(p.getPrecio());
            }
            if (c != null && p != null) {
                detalle = c.getNombres() + " " + c.getApellidos() + " — " + p.getNombre();
            }
        }

        String hoy = LocalDate.now().toString();
        pago.setFechaPago(hoy);
        pagoRepo.save(pago);

        boolean enviado = correoServicio.enviarComprobantePago(
                correoCliente, detalle, pago.getMonto(), pago.getMetodoPago(), hoy);

        if (enviado) {
            flash.addFlashAttribute("exitoPago", "Pago registrado y comprobante enviado a " + correoCliente);
        } else {
            flash.addFlashAttribute("exitoPago", "Pago registrado (no se pudo enviar el correo, revisa la configuración SMTP).");
        }

        return "redirect:/pagos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarPago(@PathVariable int id) {
        pagoRepo.deleteById(id);
        return "redirect:/pagos";
    }
}