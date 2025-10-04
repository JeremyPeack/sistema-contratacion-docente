package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import java.sql.Timestamp;
import java.time.LocalDate;

@Entity
@Table(name = "tribunal")
public class Tribunal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tribunal")
    private Long idTribunal;

    private String nombre;

    @ManyToOne
    @JoinColumn(name = "id_convocatoria")
    private Convocatoria convocatoria;

    @Column(name = "fecha_conformacion")
    private LocalDate fechaConformacion;

    private String resolucion;
    private String estado;
    private String observaciones;

    @ManyToOne
    @JoinColumn(name = "creado_por")
    private Usuario creadoPor;

    @Column(name = "fecha_creacion")
    private Timestamp fechaCreacion;

    private String integrantes;

    // Getters y setters

    public String getIntegrantes() {
        return integrantes;
    }

    public void setIntegrantes(String integrantes) {
        this.integrantes = integrantes;
    }

    public Timestamp getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Timestamp fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Usuario getCreadoPor() {
        return creadoPor;
    }

    public void setCreadoPor(Usuario creadoPor) {
        this.creadoPor = creadoPor;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getResolucion() {
        return resolucion;
    }

    public void setResolucion(String resolucion) {
        this.resolucion = resolucion;
    }

    public LocalDate getFechaConformacion() {
        return fechaConformacion;
    }

    public void setFechaConformacion(LocalDate fechaConformacion) {
        this.fechaConformacion = fechaConformacion;
    }

    public Convocatoria getConvocatoria() {
        return convocatoria;
    }

    public void setConvocatoria(Convocatoria convocatoria) {
        this.convocatoria = convocatoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Long getIdTribunal() {
        return idTribunal;
    }

    public void setIdTribunal(Long idTribunal) {
        this.idTribunal = idTribunal;
    }
}
