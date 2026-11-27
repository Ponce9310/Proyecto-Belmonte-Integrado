package com.belmonte.backend.ubicaciones.repository;

import com.belmonte.backend.ubicaciones.model.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UbicacionRepository extends JpaRepository<Ubicacion, Long> {}
