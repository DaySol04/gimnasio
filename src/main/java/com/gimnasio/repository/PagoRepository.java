package com.gimnasio.repository;

import com.gimnasio.model.Pago;
import com.gimnasio.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {

    // Muestra el historial de pagos de un cliente
    List<Pago> findByClienteOrderByFechaVencimientoDesc(Usuario cliente);

    // Para calcular el estado si esta moroso
    //Trae el ultimo pago del cliente
    Optional<Pago> findTopByClienteOrderByFechaVencimientoDesc(Usuario cliente);
}