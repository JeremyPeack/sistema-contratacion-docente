package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "tribunal_miembro")
public class TribunalMiembro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_tribunal")
    private Tribunal tribunal;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(name = "rol_tribunal")
    private String rolTribunal;

    @Column(name = "fecha_asignacion")
    private Timestamp fechaAsignacion;

    private Boolean activo;

    @Column(name = "rol_en_tribunal")
    private String rolEnTribunal;

    // Getters y setters


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Tribunal getTribunal() {
        return tribunal;
    }

    public void setTribunal(Tribunal tribunal) {
        this.tribunal = tribunal;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getRolTribunal() {
        return rolTribunal;
    }

    public void setRolTribunal(String rolTribunal) {
        this.rolTribunal = rolTribunal;
    }

    public Timestamp getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(Timestamp fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public String getRolEnTribunal() {
        return rolEnTribunal;
    }

    public void setRolEnTribunal(String rolEnTribunal) {
        this.rolEnTribunal = rolEnTribunal;
    }
}
