package ec.edu.uteq.contratacion.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "acciones_afirmativas")
public class AccionesAfirmativas implements Serializable {

    @Id
    @Column(name = "id_accion_afirmativa")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAccionAfirmativa;

    @Column(name = "certificado_conadis")
    private String certificadoConadis;

    @Column(name = "certificado_movilidad_humana")
    private String certificadoMovilidadHumana;

    @Column(name = "ecuatoriano_exterior")
    private Boolean ecuatorianoExterior;

    @Column(name = "genero")
    private String genero;

    @Column(name = "madre_cabecera_familia")
    private Boolean madreCabeceraFamilia;

    @Column(name = "persona_discapacitada")
    private Boolean personaDiscapacitada;

    @Column(name = "porcentaje_discapacidad")
    private Integer porcentajeDiscapacidad;

    /* Atención: la columna en la BD tiene un typo "resisdente_zona_rural".
       Mapear exactamente ese nombre para evitar problemas. */
    @Column(name = "resisdente_zona_rural")
    private Boolean residenteZonaRural;

    @Column(name = "id_postulante")
    private Long idPostulante;

    // getters y setters (solo muestro los relevantes)
    public Long getIdAccionAfirmativa() { return idAccionAfirmativa; }
    public void setIdAccionAfirmativa(Long id) { this.idAccionAfirmativa = id; }

    public String getCertificadoConadis() { return certificadoConadis; }
    public void setCertificadoConadis(String certificadoConadis) { this.certificadoConadis = certificadoConadis; }

    public String getCertificadoMovilidadHumana() { return certificadoMovilidadHumana; }
    public void setCertificadoMovilidadHumana(String certificadoMovilidadHumana) { this.certificadoMovilidadHumana = certificadoMovilidadHumana; }

    public Boolean getEcuatorianoExterior() { return ecuatorianoExterior; }
    public void setEcuatorianoExterior(Boolean e) { this.ecuatorianoExterior = e; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public Boolean getMadreCabeceraFamilia() { return madreCabeceraFamilia; }
    public void setMadreCabeceraFamilia(Boolean m) { this.madreCabeceraFamilia = m; }

    public Boolean getPersonaDiscapacitada() { return personaDiscapacitada; }
    public void setPersonaDiscapacitada(Boolean p) { this.personaDiscapacitada = p; }

    public Integer getPorcentajeDiscapacidad() { return porcentajeDiscapacidad; }
    public void setPorcentajeDiscapacidad(Integer p) { this.porcentajeDiscapacidad = p; }

    public Boolean getResidenteZonaRural() { return residenteZonaRural; }
    public void setResidenteZonaRural(Boolean r) { this.residenteZonaRural = r; }

    public Long getIdPostulante() { return idPostulante; }
    public void setIdPostulante(Long id) { this.idPostulante = id; }
}
