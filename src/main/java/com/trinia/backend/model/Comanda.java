package com.trinia.backend.model;
/**
 *
 * @author Francisco José Tomé Cañada
 */
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Comandas")
public class Comanda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idCom")
    private Integer idCom;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idUser", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idMesa", nullable = false)
    private Mesa mesa;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado; // "ABIERTA", "COBRADA", "ANULADA"

    @Column(name = "fechaApertura", nullable = false)
    private LocalDateTime fechaApertura;

    @Column(name = "fechaCobro")
    private LocalDateTime fechaCobro;

    @OneToMany(mappedBy = "comanda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ListaComanda> lineas = new ArrayList<>();

    @OneToMany(mappedBy = "comanda", cascade = CascadeType.ALL)
    private List<Cobro> cobros = new ArrayList<>();

    public Comanda() {}

    public Integer getIdCom() { return idCom; }
    public void setIdCom(Integer idCom) { this.idCom = idCom; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public Mesa getMesa() { return mesa; }
    public void setMesa(Mesa mesa) { this.mesa = mesa; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaApertura() { return fechaApertura; }
    public void setFechaApertura(LocalDateTime fechaApertura) { this.fechaApertura = fechaApertura; }

    public LocalDateTime getFechaCobro() { return fechaCobro; }
    public void setFechaCobro(LocalDateTime fechaCobro) { this.fechaCobro = fechaCobro; }

    public List<ListaComanda> getLineas() { return lineas; }
    public void setLineas(List<ListaComanda> lineas) { this.lineas = lineas; }

    public List<Cobro> getCobros() { return cobros; }
    public void setCobros(List<Cobro> cobros) { this.cobros = cobros; }
}
