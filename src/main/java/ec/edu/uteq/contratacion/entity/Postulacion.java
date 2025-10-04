package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "postulaciones")
public class Postulacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_postulacion")
    private Long id;

    @Column(name = "id_postulante", nullable = false)
    private Long idPostulante;

    @Column(name = "id_convocatoria", nullable = false)
    private Long idConvocatoria;

    @Column(name = "fecha_postulacion")
    private LocalDate fechaPostulacion;

    @Column(name = "estado")
    private String estado;

    // ===== getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdConvocatoria() { return idConvocatoria; }
    public void setIdConvocatoria(Long idConvocatoria) { this.idConvocatoria = idConvocatoria; }

    public Long getIdPostulante() { return idPostulante; }
    public void setIdPostulante(Long idPostulante) { this.idPostulante = idPostulante; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    //public LocalDateTime getFechaCreacion() { return fechaCreacion; }
   // public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public void setFechaPostulacion(LocalDate now) {
    }
}
