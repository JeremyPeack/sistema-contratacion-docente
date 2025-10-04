package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.dto.ConvocatoriaListadoDTO;
import ec.edu.uteq.contratacion.dto.ConvocatoriaPostulantesDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportesConvocatoriaService {

    private final JdbcTemplate jdbc;

    public ReportesConvocatoriaService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public List<ConvocatoriaListadoDTO> listarConvocatorias() {
        String sql =
                "SELECT v.id_convocatoria, v.numero_convocatoria, v.titulo, v.descripcion, v.facultad, v.departamento, " +
                        "v.nivel_academico, v.perfil_requerido, v.otros_requisitos, v.numero_vacantes, v.tipo_dedicacion, v.remuneracion_propuesta, " +
                        "v.fecha_apertura, v.fecha_cierre, COALESCE(p.total_postulantes,0) AS total_postulantes, p.ultima_postulacion " +
                        "FROM public.v_convocatoria_listado v " +
                        "LEFT JOIN public.v_convocatoria_postulantes p ON p.id_convocatoria = v.id_convocatoria " +
                        "WHERE COALESCE(p.total_postulantes,0) > 0 " +
                        "ORDER BY p.total_postulantes DESC, v.fecha_apertura DESC";

        List<Map<String,Object>> rows = jdbc.queryForList(sql);
        if (rows == null || rows.isEmpty()) return Collections.emptyList();

        return rows.stream().map(r -> {
            Long id = r.get("id_convocatoria") instanceof Number ? ((Number)r.get("id_convocatoria")).longValue() : null;
            Integer vac = r.get("numero_vacantes") instanceof Number ? ((Number)r.get("numero_vacantes")).intValue() : 0;
            Integer totalPost = r.get("total_postulantes") instanceof Number ? ((Number)r.get("total_postulantes")).intValue() : 0;
            return new ConvocatoriaListadoDTO(
                    id,
                    Objects.toString(r.get("numero_convocatoria"), ""),
                    Objects.toString(r.get("titulo"), ""),
                    Objects.toString(r.get("descripcion"), ""),
                    Objects.toString(r.get("facultad"), ""),
                    Objects.toString(r.get("departamento"), ""),
                    Objects.toString(r.get("nivel_academico"), ""),
                    Objects.toString(r.get("perfil_requerido"), ""),
                    Objects.toString(r.get("otros_requisitos"), ""),
                    vac,
                    Objects.toString(r.get("tipo_dedicacion"), ""),
                    Objects.toString(r.get("remuneracion_estimada"), ""),
                    Objects.toString(r.get("fecha_apertura"), ""),
                    Objects.toString(r.get("fecha_cierre"), ""),
                    Objects.toString(r.get("ultima_postulacion"), ""), // ultimaPostulacion
                    totalPost,
                    Objects.toString(r.get("estado"), "")
            );
        }).collect(Collectors.toList());
    }

    public List<ConvocatoriaPostulantesDTO> listarPostulantesPorConvocatoria() {
        return List.of();
    }
}