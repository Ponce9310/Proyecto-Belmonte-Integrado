package com.belmonte.backend.traslados.repository;

import com.belmonte.backend.traslados.model.Traslado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrasladoRepository extends JpaRepository<Traslado, Long> {
    List<Traslado> findBySolicitanteUsuarioIgnoreCase(String solicitanteUsuario);
}
