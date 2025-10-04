package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter
@Entity
@Table(name = "auditoria", schema = "public")
public class Auditoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_auditoria")
    private Long idAuditoria;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "tablaAfectada")
    private String tablaAfectada;

    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "ip_acceso")
    private String ipAcceso;

    @Column(name="usuario_app")
    private String usuarioApp;
    // actor username
    @Column(name="obj_roles")
    private String objRoles;

    @Column(name="obj_usuario_id")
    private Long objUsuarioId; // afectado id

    @Column(name="obj_usuario")
    private String objUsuario; // afectado username

}
