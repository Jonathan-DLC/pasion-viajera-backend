package com.pasionviajera.api.repository;

import com.pasionviajera.api.model.Pago;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PagoRepository extends JpaRepository<Pago, Integer> {
    List<Pago> findByReservaIdOrderByIdDesc(Integer reservaId);

    List<Pago> findByReservaIdInOrderByIdDesc(Collection<Integer> reservaIds);

    @EntityGraph(attributePaths = {"reserva", "reserva.usuario", "reserva.paquete", "reserva.paquete.destino"})
    Optional<Pago> findByReferencia(String referencia);

    /** Solo el ID de la reserva, para bloquearla antes de cargar el pago en la sesión de JPA. */
    @Query("select p.reserva.id from Pago p where p.referencia = :referencia")
    Optional<Integer> reservaIdDeReferencia(@Param("referencia") String referencia);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pago p where p.referencia = :referencia")
    Optional<Pago> buscarParaActualizar(@Param("referencia") String referencia);

    List<Pago> findByEstadoPago(String estadoPago);

    List<Pago> findByEstadoPagoAndProveedorAndFechaPagoBefore(String estadoPago, String proveedor, LocalDateTime limite);
}
