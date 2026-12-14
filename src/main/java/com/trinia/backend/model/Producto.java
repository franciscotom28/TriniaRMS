package com.trinia.backend.model;
/**
 *
 * @author Francisco José Tomé Cañada
 */
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idProd")
    private Integer idProd;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idCat", nullable = false)
    private Categoria categoria;

    @Column(name = "nombreProd", nullable = false, length = 100)
    private String nombreProd;

    @Column(name = "precio", nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "rutaImg", length = 255)
    private String rutaImg;

    @Column(name = "disponible", nullable = false)
    private boolean disponible = true;

    public Producto() {}

    public Integer getIdProd() { return idProd; }
    public void setIdProd(Integer idProd) { this.idProd = idProd; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public String getNombreProd() { return nombreProd; }
    public void setNombreProd(String nombreProd) { this.nombreProd = nombreProd; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }

    public String getRutaImg() { return rutaImg; }
    public void setRutaImg(String rutaImg) { this.rutaImg = rutaImg; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
}
