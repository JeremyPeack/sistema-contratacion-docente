package ec.edu.uteq.contratacion.dto;

import java.time.LocalDate;

public class PostulanteInfoDto {

    // IDs
    private Long idUsuario;
    private String username;
    private Long idPersona;
    private Long idPostulante;
    private Long idHoja;            // <- usado en el controller

    // Persona
    private String cedula;
    private String nombre;
    private String apellido;
    private String nombreCompleto;  // <- usado en el controller
    private String telefono;
    private String direccion;
    private LocalDate fechaNacimiento;
    private String genero;
    private String estadoCivil;
    private String nacionalidad;

    // Postulante / Hoja
    private String numeroRegistro;   // <- usado en el controller
    private String estado;           // <- usado en la vista/controller
    private String estadoPostulante; // <- NUEVO campo que faltaba
    private Integer completitud;     // <- usado en la vista/controller
    private LocalDate fechaRegistro; // <- usado en el controller

    // ===== GETTERS & SETTERS =====
    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public Long getIdPersona() { return idPersona; }
    public void setIdPersona(Long idPersona) { this.idPersona = idPersona; }

    public Long getIdPostulante() { return idPostulante; }
    public void setIdPostulante(Long idPostulante) { this.idPostulante = idPostulante; }

    public Long getIdHoja() { return idHoja; }
    public void setIdHoja(Long idHoja) { this.idHoja = idHoja; }

    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public String getEstadoCivil() { return estadoCivil; }
    public void setEstadoCivil(String estadoCivil) { this.estadoCivil = estadoCivil; }

    public String getNacionalidad() { return nacionalidad; }
    public void setNacionalidad(String nacionalidad) { this.nacionalidad = nacionalidad; }

    public String getNumeroRegistro() { return numeroRegistro; }
    public void setNumeroRegistro(String numeroRegistro) { this.numeroRegistro = numeroRegistro; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getEstadoPostulante() { return estadoPostulante; }
    public void setEstadoPostulante(String estadoPostulante) { this.estadoPostulante = estadoPostulante; }

    public Integer getCompletitud() { return completitud; }
    public void setCompletitud(Integer completitud) { this.completitud = completitud; }

    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
