package com.trinia.backend.controller;

import com.trinia.backend.model.*;
import com.trinia.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TriniaRestController {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private MesaRepository mesaRepository;

    @Autowired
    private ComandaRepository comandaRepository;

    @GetMapping("/categorias")
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    @GetMapping("/productos")
    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    @GetMapping("/mesas")
    public List<Mesa> listarMesas() {
        return mesaRepository.findAll();
    }

    @GetMapping("/comandas/abiertas")
    public List<Comanda> listarComandasAbiertas() {
        return comandaRepository.findByEstado("ABIERTA");
    }
}
