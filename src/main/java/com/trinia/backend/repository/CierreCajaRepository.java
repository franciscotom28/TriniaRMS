package com.trinia.backend.repository;

import com.trinia.backend.model.CierreCaja;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CierreCajaRepository extends JpaRepository<CierreCaja, Integer> {
    Optional<CierreCaja> findTopByOrderByFechaCierreDesc();
    List<CierreCaja> findAllByOrderByFechaCierreAsc();
}
