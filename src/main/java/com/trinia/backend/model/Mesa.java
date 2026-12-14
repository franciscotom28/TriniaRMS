package com.trinia.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "Mesas")
public class Mesa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idMesa")
    private Integer idMesa;

    @Column(name = "zona", nullable = false, length = 50)
    private String zona = "Barra"; // Ej: "Barra", "Salón", "Terraza"

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre; // Ej: "Barra 1", "Mesa 1", "Terraza 1"

    public Mesa() {}

    public Integer getIdMesa() { return idMesa; }
    public void setIdMesa(Integer idMesa) { this.idMesa = idMesa; }

    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}