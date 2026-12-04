package com.example.gym.controlador;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.gym.modelo.Cliente;
import com.example.gym.modelo.Matricula;
import com.example.gym.modelo.Pago;
import com.example.gym.modelo.Plan;
import com.example.gym.repositorio.ClienteRepositorio;
import com.example.gym.repositorio.MatriculaRepositorio;
import com.example.gym.repositorio.PagoRepositorio;
import com.example.gym.repositorio.PlanRepositorio;

@Controller
public class ReporteControlador {

    private final ClienteRepositorio clienteRepo;
    private final PlanRepositorio planRepo;
    private final MatriculaRepositorio matriculaRepo;
    private final PagoRepositorio pagoRepo;

    public ReporteControlador(ClienteRepositorio clienteRepo,
                              PlanRepositorio planRepo,
                              MatriculaRepositorio matriculaRepo,
                              PagoRepositorio pagoRepo) {
        this.clienteRepo = clienteRepo;
        this.planRepo = planRepo;
        this.matriculaRepo = matriculaRepo;
        this.pagoRepo = pagoRepo;
    }

    @GetMapping("/graficas")
    public String verGraficas(Model model) {
        List<Pago> pagos = pagoRepo.findAll();
        List<Matricula> matriculas = matriculaRepo.findAll();
        List<Plan> planes = planRepo.findAll();

        var ingresosPorMetodo = new LinkedHashMap<String, Double>();
        double totalRecaudado = 0.0;
        for (Pago p : pagos) {
            String metodo = (p.getMetodoPago() != null && !p.getMetodoPago().isBlank()) ? p.getMetodoPago() : "Otro";
            double monto = p.getMonto();
            ingresosPorMetodo.put(metodo, ingresosPorMetodo.getOrDefault(metodo, 0.0) + monto);
            totalRecaudado += monto;
        }

        var nombresPlanes = new HashMap<Integer, String>();
        for (Plan pl : planes) {
            nombresPlanes.put(pl.getId(), pl.getNombre());
        }

        var matriculasPorPlan = new LinkedHashMap<String, Integer>();
        for (Matricula m : matriculas) {
            String nombrePlan = nombresPlanes.getOrDefault(m.getIdPlan(), "Plan #" + m.getIdPlan());
            matriculasPorPlan.put(nombrePlan, matriculasPorPlan.getOrDefault(nombrePlan, 0) + 1);
        }

        model.addAttribute("totalClientes", clienteRepo.count());
        model.addAttribute("totalMatriculas", matriculas.size());
        model.addAttribute("totalRecaudado", totalRecaudado);
        model.addAttribute("metodosLabels", new ArrayList<>(ingresosPorMetodo.keySet()));
        model.addAttribute("metodosValores", new ArrayList<>(ingresosPorMetodo.values()));
        model.addAttribute("planesLabels", new ArrayList<>(matriculasPorPlan.keySet()));
        model.addAttribute("planesValores", new ArrayList<>(matriculasPorPlan.values()));
        return "graficas";
    }

    @GetMapping("/consultas")
    public String verConsultas(@RequestParam(required = false) String filtro, Model model) {
        var mapaClientes = new HashMap<Integer, Cliente>();
        for (Cliente c : clienteRepo.findAll()) {
            mapaClientes.put(c.getId(), c);
        }

        var mapaPlanes = new HashMap<Integer, Plan>();
        for (Plan p : planRepo.findAll()) {
            mapaPlanes.put(p.getId(), p);
        }

        String q = (filtro != null) ? filtro.trim().toLowerCase() : "";
        var resultados = new ArrayList();

        for (Matricula m : matriculaRepo.findAll()) {
            Cliente c = mapaClientes.get(m.getIdCliente());
            Plan p = mapaPlanes.get(m.getIdPlan());

            String nombreCompleto = (c != null) ? c.getNombres() + " " + c.getApellidos() : "Cliente #" + m.getIdCliente();
            String dni = (c != null && c.getDni() != null) ? c.getDni() : "-";
            String nombrePlan = (p != null) ? p.getNombre() : "Plan #" + m.getIdPlan();
            double precio = (p != null) ? p.getPrecio() : 0.0;

            boolean coincide = q.isEmpty()
                    || nombreCompleto.toLowerCase().contains(q)
                    || dni.toLowerCase().contains(q)
                    || nombrePlan.toLowerCase().contains(q);

            if (coincide) {
                var fila = new HashMap<String, Object>();
                fila.put("idMatricula", m.getId());
                fila.put("cliente", nombreCompleto);
                fila.put("dni", dni);
                fila.put("plan", nombrePlan);
                fila.put("precio", precio);
                fila.put("inicio", m.getFechaInicio());
                fila.put("fin", m.getFechaFin());
                resultados.add(fila);
            }
        }

        model.addAttribute("filtro", filtro != null ? filtro : "");
        model.addAttribute("resultados", resultados);
        return "consultas";
    }
}