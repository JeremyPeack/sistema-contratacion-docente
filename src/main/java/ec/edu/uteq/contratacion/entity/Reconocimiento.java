package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reconocimientos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Reconocimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reconocimiento")
    private Long idReconocimiento;

    @Column(name = "id_hoja")
    private Long idHoja;

    private String nombre;
    private String tipo;
    private String ambito;
    private String descripcion;

    @Column(name = "id_institucion")
    private Long idInstitucion;

    @Column(name = "fecha_obtencion")
    private LocalDate fechaObtencion;

    @Column(name = "documento_path")
    private String documentoPath;

    @Column(name = "puntaje_obtenido")
    private Double puntajeObtenido;

    private Boolean evaluado;

    @Column(name = "evaluado_por")
    private Long evaluadoPor;

    @Column(name = "fecha_evaluacion")
    private LocalDateTime fechaEvaluacion;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    private Boolean activo;
}
