package com.trinia.backend.repository;

import com.trinia.backend.model.ListaComanda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ListaComandaRepository extends JpaRepository<ListaComanda, Integer> {
    List<ListaComanda> findByComandaIdComOrderByIdDetalleAsc(Integer idCom);
}
