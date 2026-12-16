package com.trinia.backend.repository;

import com.trinia.backend.model.Comanda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ComandaRepository extends JpaRepository<Comanda, Integer> {
    Optional<Comanda> findByMesaIdMesaAndEstado(Integer idMesa, String estado);
    List<Comanda> findByEstadoAndFechaCobroBetweenOrderByFechaCobroDesc(String estado, LocalDateTime inicio, LocalDateTime fin);
    List<Comanda> findByEstadoOrderByFechaCobroDesc(String estado);
    List<Comanda> findByEstado(String estado);
}

