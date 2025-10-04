package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "solicitud_convocatoria")
public class SolicitudConvocatoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_solicitud")
    private Long id;

    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(length = 255)
    private String facultad;

    @Column(length = 100)
    private String departamento;

    @Column(length = 100)
    private String carrera;

    @Column(columnDefinition = "text")
    private String justificacion;

    @Column(name = "perfil_requerido", length = 255)
    private String perfilRequerido;

    @Column(name = "numero_vacantes")
    private Integer numeroVacantes;

    @Column(name = "tipo_dedicacion", length = 30)
    private String tipoDedicacion; // MT/TC/TP

    @Column(name = "remuneracion_propuesta", precision = 10, scale = 2)
    private BigDecimal remuneracionPropuesta;

    @Column(name = "fecha_inicio_propuesta")
    private LocalDate fechaInicioPropuesta;

    @Column(name = "duracion_meses")
    private Integer duracionMeses;

    @Column(name = "fecha_solicitud")
    private LocalDate fechaSolicitud;

    @Column(length = 255)
    private String estado; // BORRADOR/ENVIADA/...

    @Column(name = "documentos_adjuntos", columnDefinition = "text")
    private String documentosAdjuntos;

    @Column(length = 255)
    private String descripcion;
    @Column(name = "campo_amplio")
    private String campoAmplio;

    @Column(name = "campo_especifico")
    private String campoEspecifico;

    @Column(name = "campo_detallado")
    private String campoDetallado;

    // existe también en tu tabla:
    @Column(name = "numero_vacante")
    private Integer numeroVacante;
    // ...
    @Version
    @Column(name = "version")
    private Integer version;
// getters/setters si no usas Lombok


    // --- getters/setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }
    public String getFacultad() { return facultad; }
    public void setFacultad(String facultad) { this.facultad = facultad; }
    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
    public String getCarrera() { return carrera; }
    public void setCarrera(String carrera) { this.carrera = carrera; }
    public String getJustificacion() { return justificacion; }
    public void setJustificacion(String justificacion) { this.justificacion = justificacion; }
    public String getPerfilRequerido() { return perfilRequerido; }
    public void setPerfilRequerido(String perfilRequerido) { this.perfilRequerido = perfilRequerido; }
    public Integer getNumeroVacantes() { return numeroVacantes; }
    public void setNumeroVacantes(Integer numeroVacantes) { this.numeroVacantes = numeroVacantes; }
    public String getTipoDedicacion() { return tipoDedicacion; }
    public void setTipoDedicacion(String tipoDedicacion) { this.tipoDedicacion = tipoDedicacion; }
    public BigDecimal getRemuneracionPropuesta() { return remuneracionPropuesta; }
    public void setRemuneracionPropuesta(BigDecimal remuneracionPropuesta) { this.remuneracionPropuesta = remuneracionPropuesta; }
    public LocalDate getFechaInicioPropuesta() { return fechaInicioPropuesta; }
    public void setFechaInicioPropuesta(LocalDate fechaInicioPropuesta) { this.fechaInicioPropuesta = fechaInicioPropuesta; }
    public Integer getDuracionMeses() { return duracionMeses; }
    public void setDuracionMeses(Integer duracionMeses) { this.duracionMeses = duracionMeses; }
    public LocalDate getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDate fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getDocumentosAdjuntos() { return documentosAdjuntos; }
    public void setDocumentosAdjuntos(String documentosAdjuntos) { this.documentosAdjuntos = documentosAdjuntos; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getNumeroVacante() { return numeroVacante; }
    public void setNumeroVacante(Integer numeroVacante) { this.numeroVacante = numeroVacante; }

    public String getCampoAmplio() {
        return campoAmplio;
    }

    public void setCampoAmplio(String campoAmplio) {
        this.campoAmplio = campoAmplio;
    }

    public String getCampoEspecifico() {
        return campoEspecifico;
    }

    public void setCampoEspecifico(String campoEspecifico) {
        this.campoEspecifico = campoEspecifico;
    }

    public String getCampoDetallado() {
        return campoDetallado;
    }

    public void setCampoDetallado(String campoDetallado) {
        this.campoDetallado = campoDetallado;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
