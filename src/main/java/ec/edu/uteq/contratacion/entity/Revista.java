package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "revistas")
public class Revista implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_revista")
    private Long idRevista;

    @NotBlank(message = "Nombre requerido")
    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "issn", unique = true)
    private String issn;

    @Column(name = "editorial")
    private String editorial;

    @Column(name = "categoria")
    private String categoria;

    @Column(name = "factor_impacto", precision = 8, scale = 4)
    private BigDecimal factorImpacto;

    @Column(name = "indexada_en")
    private String indexadaEn;

    @Column(name = "id_pais")
    private Long idPais;

    @Column(name = "activa")
    private Boolean activa = true;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    public Revista() {}

    public Revista(Long idRevista, String nombre, String issn, String editorial, String categoria,
                   BigDecimal factorImpacto, String indexadaEn, Long idPais, Boolean activa,
                   LocalDateTime fechaCreacion) {
        this.idRevista = idRevista;
        this.nombre = nombre;
        this.issn = issn;
        this.editorial = editorial;
        this.categoria = categoria;
        this.factorImpacto = factorImpacto;
        this.indexadaEn = indexadaEn;
        this.idPais = idPais;
        this.activa = activa;
        this.fechaCreacion = fechaCreacion;
    }

    @PrePersist
    public void prePersist() {
        if (this.fechaCreacion == null) {
            this.fechaCreacion = LocalDateTime.now();
        }
        if (this.activa == null) {
            this.activa = true;
        }
    }

    public Long getIdRevista() {
        return idRevista;
    }

    public void setIdRevista(Long idRevista) {
        this.idRevista = idRevista;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getIssn() {
        return issn;
    }

    public void setIssn(String issn) {
        this.issn = issn;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getFactorImpacto() {
        return factorImpacto;
    }

    public void setFactorImpacto(BigDecimal factorImpacto) {
        this.factorImpacto = factorImpacto;
    }

    public String getIndexadaEn() {
        return indexadaEn;
    }

    public void setIndexadaEn(String indexadaEn) {
        this.indexadaEn = indexadaEn;
    }

    public Long getIdPais() {
        return idPais;
    }

    public void setIdPais(Long idPais) {
        this.idPais = idPais;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Revista revista = (Revista) o;
        return Objects.equals(idRevista, revista.idRevista);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRevista);
    }

    @Override
    public String toString() {
        return "Revista{" +
                "idRevista=" + idRevista +
                ", nombre='" + nombre + '\'' +
                ", issn='" + issn + '\'' +
                ", editorial='" + editorial + '\'' +
                ", categoria='" + categoria + '\'' +
                ", factorImpacto=" + factorImpacto +
                ", indexadaEn='" + indexadaEn + '\'' +
                ", idPais=" + idPais +
                ", activa=" + activa +
                ", fechaCreacion=" + fechaCreacion +
                '}';
    }
}
