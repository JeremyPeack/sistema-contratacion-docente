package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.Instant;

@Entity @Table(name = "roles")
@Getter @Setter
public class Rol {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre; // p.ej. POSTULANTE, ADMIN, TRIBUNAL

    @Column(name="nombre_rol")
    private String nombreRol; // si la tienes en tu tabla (opcional)

    private String descripcion;
    private Boolean activo = true;

    @Column(name = "fecha_creacion")
    private Instant fechaCreacion = Instant.now();

    @Column(name = "fecha")
    private Instant fecha; // si existe en tu tabla
}
