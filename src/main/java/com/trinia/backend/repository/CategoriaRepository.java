// CategoriaRepository.java
package com.trinia.backend.repository;
import com.trinia.backend.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {}

