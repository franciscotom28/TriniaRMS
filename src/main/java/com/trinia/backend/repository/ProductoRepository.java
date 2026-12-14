// ProductoRepository.java
package com.trinia.backend.repository;
import com.trinia.backend.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    List<Producto> findByCategoriaIdCatAndDisponibleTrue(Integer idCat);
}

