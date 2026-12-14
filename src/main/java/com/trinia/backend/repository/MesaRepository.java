package com.trinia.backend.repository;

import com.trinia.backend.model.Mesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface MesaRepository extends JpaRepository<Mesa, Integer> {
    List<Mesa> findByZonaOrderByIdMesaAsc(String zona);

    @Query("SELECT DISTINCT m.zona FROM Mesa m ORDER BY m.zona ASC")
    List<String> findDistinctZonas();
}
