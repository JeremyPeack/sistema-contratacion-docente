package ec.edu.uteq.contratacion.entity;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;



@Entity @Table(name="convocatorias")
public class Convocatoria {
    @Id @Column(name="id_convocatoria") @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long idConvocatoria;
    private String numero_convocatoria;
    private String titulo;
    private String descripcion;
    private String facultad;
    private String departamento;
    private String tipo_dedicacion;
    private LocalDate fecha_apertura;
    private LocalDate fecha_cierre;
    private String estado;

    private String nivel_academico;
    private Integer experiencia_minima_anios;
    private String experiencia_minima_descripcion;
    private String perfil_requerido;
    private String otros_requisitos;
    private Integer numero_vacantes;
    private BigDecimal remuneracion_propuesta;
    private LocalDate fecha_creacion;
    private LocalDateTime fecha_evaluacion;
    private LocalDateTime fecha_resultados;
    private Long creado_por;
    private Long aprobado_por;
    private LocalDateTime fecha_aprobacion;
    private String experiencia_minima;
    private Long id_solicitud;

    // getters/setters


    public Long getIdConvocatoria() {
        return idConvocatoria;
    }

    public void setIdConvocatoria(Long idConvocatoria) {
        this.idConvocatoria = idConvocatoria;
    }

    public String getNumero_convocatoria() {
        return numero_convocatoria;
    }

    public void setNumero_convocatoria(String numero_convocatoria) {
        this.numero_convocatoria = numero_convocatoria;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getFacultad() {
        return facultad;
    }

    public void setFacultad(String facultad) {
        this.facultad = facultad;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getTipo_dedicacion() {
        return tipo_dedicacion;
    }

    public void setTipo_dedicacion(String tipo_dedicacion) {
        this.tipo_dedicacion = tipo_dedicacion;
    }

    public LocalDate getFecha_apertura() {
        return fecha_apertura;
    }

    public void setFecha_apertura(LocalDate fecha_apertura) {
        this.fecha_apertura = fecha_apertura;
    }

    public LocalDate getFecha_cierre() {
        return fecha_cierre;
    }

    public void setFecha_cierre(LocalDate fecha_cierre) {
        this.fecha_cierre = fecha_cierre;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getNivel_academico() {
        return nivel_academico;
    }

    public void setNivel_academico(String nivel_academico) {
        this.nivel_academico = nivel_academico;
    }

    public Integer getExperiencia_minima_anios() {
        return experiencia_minima_anios;
    }

    public void setExperiencia_minima_anios(Integer experiencia_minima_anios) {
        this.experiencia_minima_anios = experiencia_minima_anios;
    }

    public String getExperiencia_minima_descripcion() {
        return experiencia_minima_descripcion;
    }

    public void setExperiencia_minima_descripcion(String experiencia_minima_descripcion) {
        this.experiencia_minima_descripcion = experiencia_minima_descripcion;
    }

    public String getPerfil_requerido() {
        return perfil_requerido;
    }

    public void setPerfil_requerido(String perfil_requerido) {
        this.perfil_requerido = perfil_requerido;
    }

    public String getOtros_requisitos() {
        return otros_requisitos;
    }

    public void setOtros_requisitos(String otros_requisitos) {
        this.otros_requisitos = otros_requisitos;
    }

    public Integer getNumero_vacantes() {
        return numero_vacantes;
    }

    public void setNumero_vacantes(Integer numero_vacantes) {
        this.numero_vacantes = numero_vacantes;
    }

    public BigDecimal getRemuneracion_propuesta() {
        return remuneracion_propuesta;
    }

    public void setRemuneracion_propuesta(BigDecimal remuneracion_propuesta) {
        this.remuneracion_propuesta = remuneracion_propuesta;
    }

    public LocalDate getFecha_creacion() {
        return fecha_creacion;
    }

    public void setFecha_creacion(LocalDate fecha_creacion) {
        this.fecha_creacion = fecha_creacion;
    }

    public LocalDateTime getFecha_evaluacion() {
        return fecha_evaluacion;
    }

    public void setFecha_evaluacion(LocalDateTime fecha_evaluacion) {
        this.fecha_evaluacion = fecha_evaluacion;
    }

    public LocalDateTime getFecha_resultados() {
        return fecha_resultados;
    }

    public void setFecha_resultados(LocalDateTime fecha_resultados) {
        this.fecha_resultados = fecha_resultados;
    }

    public Long getCreado_por() {
        return creado_por;
    }

    public void setCreado_por(Long creado_por) {
        this.creado_por = creado_por;
    }

    public Long getAprobado_por() {
        return aprobado_por;
    }

    public void setAprobado_por(Long aprobado_por) {
        this.aprobado_por = aprobado_por;
    }

    public LocalDateTime getFecha_aprobacion() {
        return fecha_aprobacion;
    }

    public void setFecha_aprobacion(LocalDateTime fecha_aprobacion) {
        this.fecha_aprobacion = fecha_aprobacion;
    }

    public String getExperiencia_minima() {
        return experiencia_minima;
    }

    public void setExperiencia_minima(String experiencia_minima) {
        this.experiencia_minima = experiencia_minima;
    }

    public Long getId_solicitud() {
        return id_solicitud;
    }

    public void setId_solicitud(Long id_solicitud) {
        this.id_solicitud = id_solicitud;
    }
}