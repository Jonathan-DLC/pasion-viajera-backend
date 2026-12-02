package com.pasionviajera.api.repository;

import com.pasionviajera.api.model.Destino;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DestinoRepository extends JpaRepository<Destino, Integer> {
    List<Destino> findByActivoTrueOrderByNombreAsc();
    Optional<Destino> findByIdAndActivoTrue(Integer id);
}
