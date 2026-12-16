package com.trinia.backend.model;
/**
 *
 * @author Francisco José Tomé Cañada
 */
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Cobros")
public class Cobro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idCobros")
    private Integer idCobros;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idCom", nullable = false)
    private Comanda comanda;

    @Column(name = "metodo", nullable = false, length = 30)
    private String metodo; // "EFECTIVO", "TARJETA, BIZUM"

    @Column(name = "importe", nullable = false, precision = 10, scale = 2)
    private BigDecimal importe;

    public Cobro() {}

    public Integer getIdCobros() { return idCobros; }
    public void setIdCobros(Integer idCobros) { this.idCobros = idCobros; }

    public Comanda getComanda() { return comanda; }
    public void setComanda(Comanda comanda) { this.comanda = comanda; }

    public String getMetodo() { return metodo; }
    public void setMetodo(String metodo) { this.metodo = metodo; }

    public BigDecimal getImporte() { return importe; }
    public void setImporte(BigDecimal importe) { this.importe = importe; }
}

