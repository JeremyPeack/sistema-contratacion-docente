package ec.edu.uteq.contratacion.dto;

public class ConvocatoriaPostulantesDTO {
    private Long idConvocatoria;
    private String numeroConvocatoria;
    private String titulo;
    private Integer totalPostulantes;
    private String ultimaPostulacion;

    public ConvocatoriaPostulantesDTO() {}

    public ConvocatoriaPostulantesDTO(Long idConvocatoria, String numeroConvocatoria,
                                      String titulo, Integer totalPostulantes,
                                      String ultimaPostulacion) {
        this.idConvocatoria = idConvocatoria;
        this.numeroConvocatoria = numeroConvocatoria;
        this.titulo = titulo;
        this.totalPostulantes = totalPostulantes;
        this.ultimaPostulacion = ultimaPostulacion;
    }

    public Long getIdConvocatoria() { return idConvocatoria; }
    public void setIdConvocatoria(Long idConvocatoria) { this.idConvocatoria = idConvocatoria; }

    public String getNumeroConvocatoria() { return numeroConvocatoria; }
    public void setNumeroConvocatoria(String numeroConvocatoria) { this.numeroConvocatoria = numeroConvocatoria; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public Integer getTotalPostulantes() { return totalPostulantes; }
    public void setTotalPostulantes(Integer totalPostulantes) { this.totalPostulantes = totalPostulantes; }

    public String getUltimaPostulacion() { return ultimaPostulacion; }
    public void setUltimaPostulacion(String ultimaPostulacion) { this.ultimaPostulacion = ultimaPostulacion; }
}