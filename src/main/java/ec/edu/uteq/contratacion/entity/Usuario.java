package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "usuario", schema = "public")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(length = 20)
    private String estado = "ACTIVO";

    @Column(name = "fecha_creacion")
    private Instant fechaCreacion = Instant.now();

    @Column(name = "ultimo_acceso")
    private Instant ultimoAcceso;

    @Column(unique = true, length = 255)
    private String uuid;


    @Column(length = 100)
    private String nombres;

    @Column(length = 100)
    private String apellidos;

    @Column(name = "primer_ingreso")
    private boolean primerIngreso = true;


    // Campos para la contraseña de PostgreSQL
    @Column(name = "postgres_username", unique = true, length = 50)
    private String postgresUsername; // Nombre de usuario de PostgreSQL

    @Column(name = "postgres_password", length = 255)
    private String postgresPassword; // Contraseña de PostgreSQL

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "usuario_rol",
            joinColumns = @JoinColumn(name = "id_usuario"),
            inverseJoinColumns = @JoinColumn(name = "id_rol")
    )
    private Set<Rol> roles = new HashSet<>();

    public Object getIdPersona() {
        return null;
    }
}


