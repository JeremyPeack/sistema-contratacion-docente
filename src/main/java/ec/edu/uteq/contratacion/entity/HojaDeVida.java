package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "hoja_de_vida")
public class HojaDeVida {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_hoja")
    private Long id;

    @Column(name = "id_postulante", nullable = false)
    private Long idPostulante;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    // ===== getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdPostulante() { return idPostulante; }
    public void setIdPostulante(Long idPostulante) { this.idPostulante = idPostulante; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
