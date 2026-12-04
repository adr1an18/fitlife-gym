package com.example.gym.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gym.modelo.Pago;

public interface PagoRepositorio extends JpaRepository<Pago, Integer> {
}