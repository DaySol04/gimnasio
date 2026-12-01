package com.gimnasio.repository;

import com.gimnasio.model.Pago;
import com.gimnasio.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {

    // Para el historial del cliente
    List<Pago> findByClienteOrderByFechaVencimientoDesc(Usuario cliente);

    // Para calcular el estado 
    Optional<Pago> findTopByClienteOrderByFechaVencimientoDesc(Usuario cliente);
}