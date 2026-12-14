package com.trinia.backend.model;
/**
 *
 * @author Francisco José Tomé Cañada
 */
import jakarta.persistence.*;

@Entity
@Table(name = "Categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idCat")
    private Integer idCat;

    @Column(name = "nombreCat", nullable = false, length = 60)
    private String nombreCat;

    @Column(name = "rutaImg", length = 255)
    private String rutaImg;

    public Categoria() {}

    public Integer getIdCat() { return idCat; }
    public void setIdCat(Integer idCat) { this.idCat = idCat; }

    public String getNombreCat() { return nombreCat; }
    public void setNombreCat(String nombreCat) { this.nombreCat = nombreCat; }

    public String getRutaImg() { return rutaImg; }
    public void setRutaImg(String rutaImg) { this.rutaImg = rutaImg; }
}
