package com.example.gym.controlador;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.gym.modelo.Cliente;
import com.example.gym.modelo.Pago;
import com.example.gym.modelo.Plan;
import com.example.gym.repositorio.ClienteRepositorio;
import com.example.gym.repositorio.PagoRepositorio;
import com.example.gym.repositorio.PlanRepositorio;
import com.example.gym.seguridad.JwtUtil;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiControlador {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final PlanRepositorio planRepo;
    private final ClienteRepositorio clienteRepo;
    private final PagoRepositorio pagoRepo;

    public ApiControlador(AuthenticationManager authManager,
                          JwtUtil jwtUtil,
                          PlanRepositorio planRepo,
                          ClienteRepositorio clienteRepo,
                          PagoRepositorio pagoRepo) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.planRepo = planRepo;
        this.clienteRepo = clienteRepo;
        this.pagoRepo = pagoRepo;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        try {
            String username = credenciales.get("username");
            String password = credenciales.get("password");

            authManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
            String token = jwtUtil.generarToken(username);

            return ResponseEntity.ok(Map.of(
                "token", token,
                "tipo", "Bearer",
                "usuario", username
            ));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales incorrectas"));
        }
    }

    @GetMapping("/planes")
    public List<Plan> listarPlanes() {
        return planRepo.findAll();
    }

    @PostMapping("/planes")
    public Plan crearPlan(@RequestBody Plan plan) {
        return planRepo.save(plan);
    }

    @GetMapping("/clientes")
    public List<Cliente> listarClientes() {
        return clienteRepo.findAll();
    }

    @GetMapping("/pagos")
    public List<Pago> listarPagos() {
        return pagoRepo.findAll();
    }
}
