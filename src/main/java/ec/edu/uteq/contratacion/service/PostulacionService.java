package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.repository.PostulacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PostulacionService {

private final PostulacionRepository repo;
private final JdbcTemplate jdbcTemplate;

@Transactional
public boolean postular(Long idPostulante, Long idConvocatoria) {
    int rows = repo.postular(idConvocatoria, idPostulante);
    return rows > 0; // true = insertado, false = ya existía
}

// Obtener todas las postulaciones recibidas usando la función SQL
public List<Map<String, Object>> obtenerPostulacionesRecibidas() {
    String sql = "SELECT * FROM fn_postulaciones_recibidas()";
    return jdbcTemplate.queryForList(sql);
}

// Obtener perfil completo del postulante
public Map<String, Object> obtenerPerfilPostulante(Long idUsuario) {
    String sql = """
            SELECT 
                p.id_postulacion,
                c.id_convocatoria,
                c.titulo,
                COALESCE(s.facultad, 'No especificada') as facultad,
                COALESCE(s.departamento, 'No especificado') as departamento,
                COALESCE(s.carrera, 'No especificada') as carrera,
                pt.nombre as nombres,
                pt.apellido as apellidos,
                pt.cedula,
                pt.correo,
                pt.telefono,
                pt.direccion,
                p.fecha_postulacion,
                p.estado,
                p.observaciones,
                p.puntaje_total
            FROM postulaciones p
            JOIN convocatorias c ON c.id_convocatoria = p.id_convocatoria
            LEFT JOIN solicitud_convocatoria s ON s.id_convocatoria = c.id_convocatoria
            JOIN postulante pt ON pt.id_postulante = p.id_postulante
            WHERE pt.id_usuario = ?
            ORDER BY p.fecha_postulacion DESC
            LIMIT 1
            """;

    List<Map<String, Object>> result = jdbcTemplate.queryForList(sql, idUsuario);
    return result.isEmpty() ? null : result.get(0);
}

// Aprobar postulación
@Transactional
public void aprobarPostulacion(Long idPostulacion) {
    String sql = "UPDATE postulaciones SET estado = 'APROBADA', fecha_evaluacion = CURRENT_TIMESTAMP WHERE id_postulacion = ?";
    int rowsAffected = jdbcTemplate.update(sql, idPostulacion);

    if (rowsAffected == 0) {
        throw new RuntimeException("No se pudo aprobar la postulación. ID no encontrado: " + idPostulacion);
    }
}

// Rechazar postulación con observaciones
@Transactional
public void rechazarPostulacion(Long idPostulacion, String observaciones) {
    String sql = """
            UPDATE postulaciones 
            SET estado = 'RECHAZADA', 
                observaciones = ?, 
                fecha_evaluacion = CURRENT_TIMESTAMP 
            WHERE id_postulacion = ?
            """;

    int rowsAffected = jdbcTemplate.update(sql, observaciones, idPostulacion);

    if (rowsAffected == 0) {
        throw new RuntimeException("No se pudo rechazar la postulación. ID no encontrado: " + idPostulacion);
    }
}

// Marcar como en revisión
@Transactional
public void marcarEnRevision(Long idPostulacion) {
    String sql = """
            UPDATE postulaciones 
            SET estado = 'EN_REVISION', 
                fecha_evaluacion = CURRENT_TIMESTAMP 
            WHERE id_postulacion = ?
            """;

    int rowsAffected = jdbcTemplate.update(sql, idPostulacion);

    if (rowsAffected == 0) {
        throw new RuntimeException("No se pudo actualizar el estado. ID no encontrado: " + idPostulacion);
    }
}

// Obtener postulantes por convocatoria
public List<Map<String, Object>> obtenerPostulantesPorConvocatoria(Long idConvocatoria) {
    String sql = """
            SELECT 
                p.id_postulacion,
                p.id_postulante,
                pt.nombre as nombres,
                pt.apellido as apellidos,
                pt.correo as email,
                pt.cedula,
                pt.telefono,
                p.fecha_postulacion,
                p.estado,
                p.puntaje_total,
                pt.id_usuario
            FROM postulaciones p
            JOIN postulante pt ON pt.id_postulante = p.id_postulante
            WHERE p.id_convocatoria = ?
            ORDER BY p.fecha_postulacion DESC
            """;

    return jdbcTemplate.queryForList(sql, idConvocatoria);
}



// Obtener detalles de una convocatoria específica
public Map<String, Object> obtenerDetalleConvocatoria(Long idConvocatoria) {
    String sql = """
            SELECT 
                c.id_convocatoria,
                c.titulo,
                COALESCE(s.facultad, 'No especificada') as facultad,
                COALESCE(s.departamento, 'No especificado') as departamento,
                COALESCE(s.carrera, 'No especificada') as carrera,
                c.estado
            FROM convocatorias c
            LEFT JOIN solicitud_convocatoria s ON s.id_convocatoria = c.id_convocatoria
            WHERE c.id_convocatoria = ?
            """;

    List<Map<String, Object>> result = jdbcTemplate.queryForList(sql, idConvocatoria);
    return result.isEmpty() ? null : result.get(0);
}

// Obtener convocatorias con número de postulantes
// Método corregido en PostulacionService
public List<Map<String, Object>> obtenerConvocatoriasConPostulantes() {
    String sql = """
        SELECT 
            c.id_convocatoria,
            c.titulo,
            COALESCE(s.facultad, 'No especificada') as facultad,
            COALESCE(s.departamento, 'No especificado') as departamento,
            COALESCE(s.carrera, 'No especificada') as carrera,
            c.estado,
            COUNT(p.id_postulacion) as total_postulantes,
            COUNT(CASE WHEN p.estado = 'APROBADA' THEN 1 END) as aprobados,
            COUNT(CASE WHEN p.estado = 'RECHAZADA' THEN 1 END) as rechazados
        FROM convocatorias c
        LEFT JOIN solicitud_convocatoria s ON s.id_convocatoria = c.id_convocatoria
        LEFT JOIN postulaciones p ON p.id_convocatoria = c.id_convocatoria
        WHERE c.estado IN ('PUBLICADA', 'APROBADA')  -- Cambio aquí: incluir APROBADA también
        GROUP BY c.id_convocatoria, c.titulo, s.facultad, s.departamento, s.carrera, c.estado
        HAVING COUNT(p.id_postulacion) > 0  -- Solo mostrar convocatorias que tienen postulantes
        ORDER BY COUNT(p.id_postulacion) DESC
        """;

    List<Map<String, Object>> resultado = jdbcTemplate.queryForList(sql);

    // Debug: mostrar los datos obtenidos
    System.out.println("Query ejecutada, resultados: " + resultado.size());
    for (Map<String, Object> fila : resultado) {
        System.out.println("Fila: " + fila);
    }

    return resultado;
}

// Verificar si un postulante ya se postuló a una convocatoria
public boolean yaSePostulo(Long idPostulante, Long idConvocatoria) {
    String sql = "SELECT COUNT(*) FROM postulaciones WHERE id_postulante = ? AND id_convocatoria = ?";
    Integer count = jdbcTemplate.queryForObject(sql, Integer.class, idPostulante, idConvocatoria);
    return count != null && count > 0;
}

// Contar postulaciones por estado
public Map<String, Object> obtenerEstadisticasPostulaciones() {
    String sql = """
            SELECT 
                COUNT(*) as total,
                COUNT(CASE WHEN estado = 'REGISTRADA' THEN 1 END) as registradas,
                COUNT(CASE WHEN estado = 'ENVIADA' THEN 1 END) as enviadas,
                COUNT(CASE WHEN estado = 'EN_REVISION' THEN 1 END) as en_revision,
                COUNT(CASE WHEN estado = 'APROBADA' THEN 1 END) as aprobadas,
                COUNT(CASE WHEN estado = 'RECHAZADA' THEN 1 END) as rechazadas
            FROM postulaciones
            """;

    List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
    return result.isEmpty() ? null : result.get(0);
}
    // Método corregido para obtener información completa del postulante
    public Map<String, Object> obtenerDetallePostulacion(Long idPostulacion) {
        String sql = """
        SELECT 
            -- Datos de postulación
            p.id_postulacion,
            p.fecha_postulacion,
            p.estado,
            p.observaciones,
            p.puntaje_total,
            
            -- Datos de convocatoria
            c.id_convocatoria,
            c.titulo,
            c.descripcion as descripcion_convocatoria,
            
            -- Datos del postulante/persona
            pt.id_postulante,
            pt.numero_registro,
            pe.cedula,
            pe.nombre as nombres,
            pe.apellido as apellidos,
            pe.telefono,
            pe.direccion,
            pe.fecha_nacimiento,
            pe.genero,
            pe.estado_civil,
            pe.nacionalidad,
            
            -- Datos de usuario
            u.email as correo,
            
            -- Datos de hoja de vida
            hv.id_hoja,
            hv.completitud_porcentaje,
            hv.fecha_actualizacion as ultima_actualizacion
            
        FROM postulaciones p
        JOIN convocatorias c ON c.id_convocatoria = p.id_convocatoria
        JOIN postulante pt ON pt.id_postulante = p.id_postulante
        JOIN persona pe ON pe.id_persona = pt.id_persona
        LEFT JOIN usuario u ON u.id_usuario = pe.id_usuario
        LEFT JOIN hoja_de_vida hv ON hv.id_postulante = pt.id_postulante
        WHERE p.id_postulacion = ?
        """;

        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql, idPostulacion);

        if (result.isEmpty()) {
            return null;
        }

        Map<String, Object> detalle = result.get(0);
        Long idHoja = (Long) detalle.get("id_hoja");

        // Si existe hoja de vida, obtener información adicional
        if (idHoja != null) {
            // Obtener formación académica
            detalle.put("formacion_academica", obtenerFormacionAcademica(idHoja));

            // Obtener experiencia laboral
            detalle.put("experiencia_laboral", obtenerExperienciaLaboral(idHoja));

            // Obtener publicaciones
            detalle.put("publicaciones", obtenerPublicaciones(idHoja));

            // Obtener reconocimientos
            detalle.put("reconocimientos", obtenerReconocimientos(idHoja));

            // Obtener certificados
            detalle.put("certificados", obtenerCertificados(idHoja));
        }

        return detalle;
    }

    // Métodos auxiliares para obtener información de hoja de vida
    private List<Map<String, Object>> obtenerFormacionAcademica(Long idHoja) {
        String sql = """
        SELECT 
            fa.nivel_academico,
            fa.area,
            fa.institucion,
            fa.pais,
            fa.fecha_inicio,
            fa.fecha_fin,
            fa.puntaje_obtenido
        FROM formacion_academica fa
        WHERE fa.id_hoja = ?
        ORDER BY fa.fecha_fin DESC NULLS FIRST
        """;
        return jdbcTemplate.queryForList(sql, idHoja);
    }

    private List<Map<String, Object>> obtenerExperienciaLaboral(Long idHoja) {
        String sql = """
        SELECT 
            el.cargo,
            el.institucion,
            el.tipo_experiencia,
            el.fecha_inicio,
            el.fecha_fin,
            el.actualmente_trabajando,
            el.puntaje_obtenido
        FROM experiencia_laboral el
        WHERE el.id_hoja = ? AND el.activo = true
        ORDER BY el.fecha_inicio DESC
        """;
        return jdbcTemplate.queryForList(sql, idHoja);
    }

    private List<Map<String, Object>> obtenerPublicaciones(Long idHoja) {
        String sql = """
        SELECT 
            pub.titulo,
            pub.tipo_publicacion,
            pub.fecha_publicacion,
            pub.editorial,
            pub.autor_principal,
            pub.puntaje_obtenido
        FROM publicaciones pub
        WHERE pub.id_hoja = ? AND pub.activo = true
        ORDER BY pub.fecha_publicacion DESC
        """;
        return jdbcTemplate.queryForList(sql, idHoja);
    }

    private List<Map<String, Object>> obtenerReconocimientos(Long idHoja) {
        String sql = """
        SELECT 
            r.nombre,
            r.tipo,
            r.ambito,
            r.fecha_obtencion,
            r.puntaje_obtenido
        FROM reconocimientos r
        WHERE r.id_hoja = ? AND r.activo = true
        ORDER BY r.fecha_obtencion DESC
        """;
        return jdbcTemplate.queryForList(sql, idHoja);
    }

    private List<Map<String, Object>> obtenerCertificados(Long idHoja) {
        String sql = """
        SELECT 
            cert.titulo,
            cert.tipo_certificado,
            cert.area,
            cert.duracion_horas,
            cert.fecha_inicio,
            cert.fecha_fin,
            cert.modalidad,
            cert.puntaje_obtenido
        FROM certificados cert
        WHERE cert.id_hoja = ? AND cert.activo = true
        ORDER BY cert.fecha_inicio DESC
        """;
        return jdbcTemplate.queryForList(sql, idHoja);
    }

}