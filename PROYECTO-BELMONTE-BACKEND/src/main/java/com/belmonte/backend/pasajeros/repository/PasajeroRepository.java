package com.belmonte.backend.pasajeros.repository;

import com.belmonte.backend.pasajeros.model.Pasajero;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasajeroRepository extends JpaRepository<Pasajero, Long> {

    java.util.Optional<Pasajero> findByUsuarioId(Long usuarioId);
}
