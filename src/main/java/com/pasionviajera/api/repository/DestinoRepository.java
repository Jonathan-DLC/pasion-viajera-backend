package com.pasionviajera.api.repository;

import com.pasionviajera.api.model.Destino;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DestinoRepository extends JpaRepository<Destino, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Destino d where d.id = :id")
    Optional<Destino> buscarParaActualizar(@Param("id") Integer id);

    List<Destino> findByActivoTrueOrderByNombreAsc();
    Optional<Destino> findByIdAndActivoTrue(Integer id);
}
