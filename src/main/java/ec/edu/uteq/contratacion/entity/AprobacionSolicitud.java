package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "aprobacion_solicitud")
public class AprobacionSolicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aprobacion")
    private Long idAprobacion;

    @Column(name = "id_solicitud", nullable = false)
    private Long idSolicitud;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @Column(name = "estado_aprobacion", nullable = false, length = 255)
    private String estadoAprobacion;  // APROBADA | RECHAZADA | MODIFICACION_REQUERIDA

    @Column(name = "fecha_aprobacion")
    private LocalDate fechaAprobacion;

    @Column(name = "observaciones", columnDefinition = "text")
    private String observaciones;

    @Column(name = "modificaciones_requeridas", columnDefinition = "text")
    private String modificacionesRequeridas;

    @Column(name = "observacion", length = 255)
    private String observacion;

    // ...
    @Version
    @Column(name = "version")
    private Integer version;
// getters/setters si no usas Lombok


    // Getters/Setters
    public Long getIdAprobacion() { return idAprobacion; }
    public void setIdAprobacion(Long idAprobacion) { this.idAprobacion = idAprobacion; }

    public Long getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(Long idSolicitud) { this.idSolicitud = idSolicitud; }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public String getEstadoAprobacion() { return estadoAprobacion; }
    public void setEstadoAprobacion(String estadoAprobacion) { this.estadoAprobacion = estadoAprobacion; }

    public LocalDate getFechaAprobacion() { return fechaAprobacion; }
    public void setFechaAprobacion(LocalDate fechaAprobacion) { this.fechaAprobacion = fechaAprobacion; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getModificacionesRequeridas() { return modificacionesRequeridas; }
    public void setModificacionesRequeridas(String modificacionesRequeridas) { this.modificacionesRequeridas = modificacionesRequeridas; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }


    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
