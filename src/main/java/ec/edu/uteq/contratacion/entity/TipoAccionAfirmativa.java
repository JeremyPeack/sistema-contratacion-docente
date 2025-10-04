package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "tipos_accion_afirmativa")
public class TipoAccionAfirmativa implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo")
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String codigo;

    @Column(nullable = false, length = 500)
    private String descripcion;

    @Column(name = "puntaje_adicional", nullable = false, precision = 10, scale = 2)
    private BigDecimal puntajeAdicional;

    @Column(name = "requiere_documento", nullable = false)
    private Boolean requiereDocumento = Boolean.FALSE;

    @Column(name = "requiere_valor", nullable = false)
    private Boolean requiereValor = Boolean.FALSE;

    @Column(nullable = false)
    private Boolean activo = Boolean.TRUE;

    public TipoAccionAfirmativa() {
    }

    public TipoAccionAfirmativa(Long id) {
        this.id = id;
    }

    // --- Getters / Setters ---
    public Long getId() {
        return id;
    }

    // setter id (útil para pruebas y frameworks)
    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo != null ? codigo.trim().toUpperCase() : null;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion != null ? descripcion.trim() : null;
    }

    public BigDecimal getPuntajeAdicional() {
        return puntajeAdicional;
    }

    public void setPuntajeAdicional(BigDecimal puntajeAdicional) {
        this.puntajeAdicional = puntajeAdicional;
    }

    public Boolean getRequiereDocumento() {
        return requiereDocumento;
    }

    public void setRequiereDocumento(Boolean requiereDocumento) {
        this.requiereDocumento = requiereDocumento == null ? Boolean.FALSE : requiereDocumento;
    }

    public Boolean getRequiereValor() {
        return requiereValor;
    }

    public void setRequiereValor(Boolean requiereValor) {
        this.requiereValor = requiereValor == null ? Boolean.FALSE : requiereValor;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo == null ? Boolean.TRUE : activo;
    }

    // --- equals / hashCode / toString ---
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TipoAccionAfirmativa)) return false;
        TipoAccionAfirmativa that = (TipoAccionAfirmativa) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "TipoAccionAfirmativa{" +
                "id=" + id +
                ", codigo='" + codigo + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", puntajeAdicional=" + puntajeAdicional +
                ", requiereDocumento=" + requiereDocumento +
                ", requiereValor=" + requiereValor +
                ", activo=" + activo +
                '}';
    }
}
