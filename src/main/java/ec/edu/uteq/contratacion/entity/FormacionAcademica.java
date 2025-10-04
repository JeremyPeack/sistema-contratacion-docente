package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "formacion_academica")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FormacionAcademica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_formacion")
    private Long idFormacion;

    @Column(name = "id_hoja", nullable = false)
    private Long idHoja;

    @Column(name = "nivel_academico", length = 255)
    private String nivelAcademico;

    @Column(name = "area", length = 255)
    private String area;


    @Column(name = "institucion", length = 255)
    private String institucion;

    @Column(name = "pais", length = 255)
    private String pais;

    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Column(name = "puntaje_obtenido")
    private Double puntajeObtenido;


    @Column(name = "campo_amplio")
    private String campoAmplio;

    @Column(name = "campo_especifico")
    private String campoEspecifico;

    @Column(name = "campo_detallado")
    private String campoDetallado;

    @Column(name = "documento_path")
    private String documentoPath;
    // IMPORTANTE: No existe columna "titulo". Si lo quieres como alias de UI:
    @Transient
    private String titulo; // opcional para la vista; no se mapea a DB
}
