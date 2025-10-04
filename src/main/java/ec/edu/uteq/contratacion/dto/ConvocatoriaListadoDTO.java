package ec.edu.uteq.contratacion.dto;

import java.io.Serializable;

public class ConvocatoriaListadoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long idConvocatoria;
    private String numeroConvocatoria;
    private String titulo;
    private String descripcion;
    private String facultad;
    private String departamento;
    private String nivelAcademico;
    private String perfilRequerido;
    private String otrosRequisitos;
    private Integer numeroVacantes;
    private String tipoDedicacion;
    private String remuneracionPropuesta;
    private String fechaApertura;
    private String fechaCierre;
    private String ultimaPostulacion;
    private Integer totalPostulantes;
    private String estado;

    public ConvocatoriaListadoDTO() {}

    public ConvocatoriaListadoDTO(Long idConvocatoria,
                                  String numeroConvocatoria,
                                  String titulo,
                                  String descripcion,
                                  String facultad,
                                  String departamento,
                                  String nivelAcademico,
                                  String perfilRequerido,
                                  String otrosRequisitos,
                                  Integer numeroVacantes,
                                  String tipoDedicacion,
                                  String remuneracionPropuesta,
                                  String fechaApertura,
                                  String fechaCierre,
                                  String ultimaPostulacion,
                                  Integer totalPostulantes,
                                  String estado) {
        this.idConvocatoria = idConvocatoria;
        this.numeroConvocatoria = numeroConvocatoria;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.facultad = facultad;
        this.departamento = departamento;
        this.nivelAcademico = nivelAcademico;
        this.perfilRequerido = perfilRequerido;
        this.otrosRequisitos = otrosRequisitos;
        this.numeroVacantes = numeroVacantes;
        this.tipoDedicacion = tipoDedicacion;
        this.remuneracionPropuesta = remuneracionPropuesta;
        this.fechaApertura = fechaApertura;
        this.fechaCierre = fechaCierre;
        this.ultimaPostulacion = ultimaPostulacion;
        this.totalPostulantes = totalPostulantes;
        this.estado = estado;
    }

    public Long getIdConvocatoria() { return idConvocatoria; }
    public void setIdConvocatoria(Long idConvocatoria) { this.idConvocatoria = idConvocatoria; }

    public String getNumeroConvocatoria() { return numeroConvocatoria; }
    public void setNumeroConvocatoria(String numeroConvocatoria) { this.numeroConvocatoria = numeroConvocatoria; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getFacultad() { return facultad; }
    public void setFacultad(String facultad) { this.facultad = facultad; }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }

    public String getNivelAcademico() { return nivelAcademico; }
    public void setNivelAcademico(String nivelAcademico) { this.nivelAcademico = nivelAcademico; }

    public String getPerfilRequerido() { return perfilRequerido; }
    public void setPerfilRequerido(String perfilRequerido) { this.perfilRequerido = perfilRequerido; }

    public String getOtrosRequisitos() { return otrosRequisitos; }
    public void setOtrosRequisitos(String otrosRequisitos) { this.otrosRequisitos = otrosRequisitos; }

    public Integer getNumeroVacantes() { return numeroVacantes; }
    public void setNumeroVacantes(Integer numeroVacantes) { this.numeroVacantes = numeroVacantes; }

    public String getTipoDedicacion() { return tipoDedicacion; }
    public void setTipoDedicacion(String tipoDedicacion) { this.tipoDedicacion = tipoDedicacion; }

    public String getRemuneracionPropuesta() { return remuneracionPropuesta; }
    public void setRemuneracionPropuesta(String remuneracionPropuesta) { this.remuneracionPropuesta = remuneracionPropuesta; }

    public String getFechaApertura() { return fechaApertura; }
    public void setFechaApertura(String fechaApertura) { this.fechaApertura = fechaApertura; }

    public String getFechaCierre() { return fechaCierre; }
    public void setFechaCierre(String fechaCierre) { this.fechaCierre = fechaCierre; }

    public String getUltimaPostulacion() { return ultimaPostulacion; }
    public void setUltimaPostulacion(String ultimaPostulacion) { this.ultimaPostulacion = ultimaPostulacion; }

    public Integer getTotalPostulantes() { return totalPostulantes; }
    public void setTotalPostulantes(Integer totalPostulantes) { this.totalPostulantes = totalPostulantes; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
