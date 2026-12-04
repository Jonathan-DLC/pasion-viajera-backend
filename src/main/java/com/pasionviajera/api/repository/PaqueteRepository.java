package com.pasionviajera.api.repository;

import com.pasionviajera.api.model.PaqueteViaje;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaqueteRepository extends JpaRepository<PaqueteViaje, Integer> {
    List<PaqueteViaje> findByDestinoActivoTrueOrderByTituloAsc();
    Optional<PaqueteViaje> findByIdAndDestinoActivoTrue(Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PaqueteViaje p where p.id = :id")
    Optional<PaqueteViaje> buscarParaActualizar(@Param("id") Integer id);
}
