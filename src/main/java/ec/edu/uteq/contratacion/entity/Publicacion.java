package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "publicaciones")
public class Publicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_publicacion")
    private Long idPublicacion;

    @Column(name = "id_hoja")
    private Long idHoja;

    @Column(name = "titulo", length = 1024, nullable = false)
    private String titulo;

    @Column(name = "tipo_publicacion", length = 200)
    private String tipoPublicacion;

    @Column(name = "tipo_de_publicacion", length = 255)
    private String tipoDePublicacion;

    @Column(name = "id_revista")
    private Long idRevista;

    @Column(name = "editorial", length = 255)
    private String editorial;

    @Column(name = "revista_editorial", length = 255)
    private String revistaEditorial;

    @Column(name = "isbn", length = 100)
    private String isbn;

    @Column(name = "issn", length = 255)
    private String issn;

    @Column(name = "fecha_publicacion")
    private LocalDate fechaPublicacion;

    @Column(name = "url", length = 500)
    private String url;

    @Column(name = "doi", length = 200)
    private String doi;

    @Column(name = "paginas", length = 100)
    private String paginas;

    @Column(name = "volumen", length = 50)
    private String volumen;

    @Column(name = "numero", length = 50)
    private String numero;

    @Lob
    @Column(name = "coautores", columnDefinition = "text")
    private String coautores;

    @Column(name = "autor_principal")
    private Boolean autorPrincipal;

    @Column(name = "puntaje_obtenido")
    private Double puntajeObtenido;

    @Column(name = "evaluado")
    private Boolean evaluado;

    @Column(name = "evaluado_por")
    private Long evaluadoPor;

    @Column(name = "fecha_evaluacion")
    private LocalDateTime fechaEvaluacion;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @Column(name = "activo")
    private Boolean activo;

    /* Getters y Setters */

    public Long getIdPublicacion() { return idPublicacion; }
    public void setIdPublicacion(Long idPublicacion) { this.idPublicacion = idPublicacion; }

    public Long getIdHoja() { return idHoja; }
    public void setIdHoja(Long idHoja) { this.idHoja = idHoja; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getTipoPublicacion() { return tipoPublicacion; }
    public void setTipoPublicacion(String tipoPublicacion) { this.tipoPublicacion = tipoPublicacion; }

    public String getTipoDePublicacion() { return tipoDePublicacion; }
    public void setTipoDePublicacion(String tipoDePublicacion) { this.tipoDePublicacion = tipoDePublicacion; }

    public Long getIdRevista() { return idRevista; }
    public void setIdRevista(Long idRevista) { this.idRevista = idRevista; }

    public String getEditorial() { return editorial; }
    public void setEditorial(String editorial) { this.editorial = editorial; }

    public String getRevistaEditorial() { return revistaEditorial; }
    public void setRevistaEditorial(String revistaEditorial) { this.revistaEditorial = revistaEditorial; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getIssn() { return issn; }
    public void setIssn(String issn) { this.issn = issn; }

    public LocalDate getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDate fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getDoi() { return doi; }
    public void setDoi(String doi) { this.doi = doi; }

    public String getPaginas() { return paginas; }
    public void setPaginas(String paginas) { this.paginas = paginas; }

    public String getVolumen() { return volumen; }
    public void setVolumen(String volumen) { this.volumen = volumen; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getCoautores() { return coautores; }
    public void setCoautores(String coautores) { this.coautores = coautores; }

    public Boolean getAutorPrincipal() { return autorPrincipal; }
    public void setAutorPrincipal(Boolean autorPrincipal) { this.autorPrincipal = autorPrincipal; }

    public Double getPuntajeObtenido() { return puntajeObtenido; }
    public void setPuntajeObtenido(Double puntajeObtenido) { this.puntajeObtenido = puntajeObtenido; }

    public Boolean getEvaluado() { return evaluado; }
    public void setEvaluado(Boolean evaluado) { this.evaluado = evaluado; }

    public Long getEvaluadoPor() { return evaluadoPor; }
    public void setEvaluadoPor(Long evaluadoPor) { this.evaluadoPor = evaluadoPor; }

    public LocalDateTime getFechaEvaluacion() { return fechaEvaluacion; }
    public void setFechaEvaluacion(LocalDateTime fechaEvaluacion) { this.fechaEvaluacion = fechaEvaluacion; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
