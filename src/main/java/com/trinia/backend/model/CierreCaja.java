package com.trinia.backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "CierresCaja")
public class CierreCaja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idCierre")
    private Integer idCierre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "idUser", nullable = false)
    private Usuario usuario;

    @Column(name = "fechaCierre", nullable = false)
    private LocalDateTime fechaCierre;

    @Column(name = "efectivoContado", nullable = false, precision = 10, scale = 2)
    private BigDecimal efectivoContado;

    public CierreCaja() {}

    public Integer getIdCierre() { return idCierre; }
    public void setIdCierre(Integer idCierre) { this.idCierre = idCierre; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public LocalDateTime getFechaCierre() { return fechaCierre; }
    public void setFechaCierre(LocalDateTime fechaCierre) { this.fechaCierre = fechaCierre; }

    public BigDecimal getEfectivoContado() { return efectivoContado; }
    public void setEfectivoContado(BigDecimal efectivoContado) { this.efectivoContado = efectivoContado; }
}
