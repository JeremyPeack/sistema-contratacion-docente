package ec.edu.uteq.contratacion.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PublicacionDto {
    private Long idPublicacion;
    private Long idHoja;
    private String titulo;
    private String tipoPublicacion;
    private Long idRevista;
    private String editorial;
    private String revistaEditorial;
    private LocalDate fechaPublicacion;
    private String url;
    private String doi;
    private String isbn;
    private String paginas;
    private String volumen;
    private String numero;
    private String coautores;
    private Boolean autorPrincipal;
    private Double puntajeObtenido;
    private Boolean evaluado;
    private Long evaluadoPor;
    private LocalDateTime fechaEvaluacion;
    private LocalDateTime fechaRegistro;
    private Boolean activo;
    private String issn;
    private String tipoDePublicacion;

    // Getters / Setters
    public Long getIdPublicacion() { return idPublicacion; }
    public void setIdPublicacion(Long idPublicacion) { this.idPublicacion = idPublicacion; }

    public Long getIdHoja() { return idHoja; }
    public void setIdHoja(Long idHoja) { this.idHoja = idHoja; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getTipoPublicacion() { return tipoPublicacion; }
    public void setTipoPublicacion(String tipoPublicacion) { this.tipoPublicacion = tipoPublicacion; }

    public Long getIdRevista() { return idRevista; }
    public void setIdRevista(Long idRevista) { this.idRevista = idRevista; }

    public String getEditorial() { return editorial; }
    public void setEditorial(String editorial) { this.editorial = editorial; }

    public String getRevistaEditorial() { return revistaEditorial; }
    public void setRevistaEditorial(String revistaEditorial) { this.revistaEditorial = revistaEditorial; }

    public LocalDate getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDate fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getDoi() { return doi; }
    public void setDoi(String doi) { this.doi = doi; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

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

    public String getIssn() { return issn; }
    public void setIssn(String issn) { this.issn = issn; }

    public String getTipoDePublicacion() { return tipoDePublicacion; }
    public void setTipoDePublicacion(String tipoDePublicacion) { this.tipoDePublicacion = tipoDePublicacion; }
}
