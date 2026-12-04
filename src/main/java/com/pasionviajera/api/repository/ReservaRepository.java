package com.pasionviajera.api.repository;

import com.pasionviajera.api.model.Reserva;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository extends JpaRepository<Reserva, Integer> {
    List<Reserva> findByUsuarioIdOrderByIdDesc(Integer usuarioId);
    Optional<Reserva> findByIdAndUsuarioId(Integer id, Integer usuarioId);
}
