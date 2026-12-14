package com.trinia.backend.repository;

import com.trinia.backend.model.Cobro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface CobroRepository extends JpaRepository<Cobro, Integer> {

    @Query("SELECT c FROM Cobro c WHERE c.comanda.estado = 'COBRADA' AND c.comanda.fechaCobro > :inicio AND c.comanda.fechaCobro <= :fin")
    List<Cobro> findCobrosEntreFechas(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    List<Cobro> findByComandaIdCom(Integer idCom);
}
