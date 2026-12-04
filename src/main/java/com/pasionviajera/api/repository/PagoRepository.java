package com.pasionviajera.api.repository;

import com.pasionviajera.api.model.Pago;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Integer> {
    List<Pago> findByReservaIdOrderByIdDesc(Integer reservaId);
}
