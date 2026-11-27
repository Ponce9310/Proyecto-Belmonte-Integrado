package com.belmonte.backend.administradores.repository;

import com.belmonte.backend.administradores.model.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdministradorRepository extends JpaRepository<Administrador, Long> {

    java.util.Optional<Administrador> findByUsuarioId(Long usuarioId);
}
