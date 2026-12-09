package com.pasionviajera.api.repository;

import com.pasionviajera.api.model.Reserva;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Integer> {
    List<Reserva> findByUsuarioIdOrderByIdDesc(Integer usuarioId);
    Optional<Reserva> findByIdAndUsuarioId(Integer id, Integer usuarioId);

    @EntityGraph(attributePaths = {"usuario", "paquete"})
    List<Reserva> findAllByOrderByIdDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reserva r where r.id = :id")
    Optional<Reserva> buscarParaActualizar(@Param("id") Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reserva r where r.id = :id and r.usuario.id = :usuarioId")
    Optional<Reserva> buscarPropiaParaActualizar(@Param("id") Integer id, @Param("usuarioId") Integer usuarioId);
}
