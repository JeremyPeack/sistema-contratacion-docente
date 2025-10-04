package ec.edu.uteq.contratacion.controller;

import ec.edu.uteq.contratacion.dto.PostulanteInfoDto;
import ec.edu.uteq.contratacion.dto.PublicacionDto;
import ec.edu.uteq.contratacion.entity.FormacionAcademica;
import ec.edu.uteq.contratacion.entity.Persona;
import ec.edu.uteq.contratacion.entity.Reconocimiento;
import ec.edu.uteq.contratacion.entity.Publicacion;
import ec.edu.uteq.contratacion.entity.AccionesAfirmativas;
import ec.edu.uteq.contratacion.repository.*;
import org.springframework.validation.BindingResult;
import jakarta.servlet.http.HttpServletRequest;
import ec.edu.uteq.contratacion.service.PostulanteContextService;
import ec.edu.uteq.contratacion.service.PublicacionService;
import ec.edu.uteq.contratacion.service.AccionAfirmativaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.web.csrf.CsrfToken;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/postulante")
public class PostulanteController {

    private final JdbcTemplate jdbcTemplate;
    private final JdbcTemplate jdbc;
    private final PostulanteContextService ctx;
    private final FormacionAcademicaRepository formRepo;
    private final UsuarioRepository uRepo;
    private final PersonaRepository pRepo;
    private final ConvocatoriaRepository convocatoriaRepo;
    private final PostulacionRepository postulacionRepo;
    private final ReconocimientosRepository reconocimientosRepo;
    private final PublicacionService publicacionService;
    private final PublicacionRepository publicacionRepo;
    private final AccionesAfirmativasRepository accionesRepo;
    private final AccionAfirmativaService accionAfirmativaService;

    private static final Logger log = LoggerFactory.getLogger(PostulanteController.class);

    // Constantes validación reconocimientos
    private static final Set<String> AMBITOS_VALIDOS = Set.of("LOCAL", "NACIONAL", "INTERNACIONAL");
    private static final Set<String> TIPOS_VALIDOS   = Set.of("PREMIO", "MENCION", "DISTINCION", "BECA");

    public PostulanteController(JdbcTemplate jdbcTemplate,
                                PostulanteContextService ctx,
                                FormacionAcademicaRepository formRepo,
                                UsuarioRepository uRepo,
                                PersonaRepository pRepo,
                                JdbcTemplate jdbc,
                                ConvocatoriaRepository convocatoriaRepo,
                                PostulacionRepository postulacionRepo,
                                ReconocimientosRepository reconocimientosRepo,
                                PublicacionService publicacionService,
                                PublicacionRepository publicacionRepo,
                                AccionesAfirmativasRepository accionesRepo,
                                AccionAfirmativaService accionAfirmativaService) {
        this.jdbcTemplate = jdbcTemplate;
        this.ctx = ctx;
        this.formRepo = formRepo;
        this.uRepo = uRepo;
        this.pRepo = pRepo;
        this.jdbc = jdbc;
        this.convocatoriaRepo = convocatoriaRepo;
        this.postulacionRepo = postulacionRepo;
        this.reconocimientosRepo = reconocimientosRepo;
        this.publicacionService = publicacionService;
        this.publicacionRepo = publicacionRepo;
        this.accionesRepo = accionesRepo;
        this.accionAfirmativaService = accionAfirmativaService;
    }

    @ModelAttribute
    public void addGlobalAttributes(Model model, Authentication auth, CsrfToken csrf, HttpServletRequest request) {
        if (csrf != null) model.addAttribute("_csrf", csrf);
        if (auth != null) model.addAttribute("username", auth.getName());
        if (request != null) model.addAttribute("cur", request.getRequestURI());
    }

    @Value("${app.upload.dir:${user.home}/uploads}")
    private String appUploadBase;

    private Path getPublicacionesBasePath() {
        return Paths.get(appUploadBase).resolve("publicaciones");
    }

    private List<Map<String, Object>> obtenerInstituciones() {
        return jdbc.queryForList("SELECT id_institucion, nombre FROM instituciones");
    }

    private List<Map<String, Object>> obtenerRevistas() {
        return jdbc.queryForList("SELECT id_revista AS id, nombre FROM revistas WHERE activa = true ORDER BY nombre");
    }

    private List<Map<String, Object>> obtenerUsuariosEvaluadores() {
        return jdbc.queryForList("""
            SELECT id_usuario AS id, COALESCE(nombres, username) AS nombre
            FROM usuario
            WHERE estado='ACTIVO'
            ORDER BY nombres NULLS LAST, username
        """);
    }

    /* =================== DASHBOARD / PERFIL / INFO / RESIDENCIA =================== */

    @GetMapping
    public String dashboard(Authentication auth, Model m,
                            @RequestParam(value = "ok", required = false) String ok) {
        var usuario = ctx.ensure(auth);
        boolean sinPersona = (pRepo.findByUsuarioId(usuario.idUsuario()) == null);
        if (sinPersona) return "redirect:/postulante/perfil";
        m.addAttribute("titulo", "Panel del Postulante");
        m.addAttribute("ok", ok);
        return "postulante/dashboard_postulante";
    }

    // Hoja de vida
    @GetMapping("/hoja")
    public String hoja(Authentication auth, Model m) {
        var c = ctx.ensure(auth);
        if (pRepo.findByUsuarioId(c.idUsuario()) == null) return "redirect:/postulante/perfil";

        String sql = """
            SELECT
              hv.id_hoja                                AS id_hoja,
              COALESCE(po.numero_registro,'')           AS numero_registro,
              COALESCE(hv.estado,'EN_PROCESO')          AS estado,
              COALESCE(hv.completitud_porcentaje,0)     AS completitud,
              TRIM(COALESCE(pe.nombre,'')||' '||COALESCE(pe.apellido,'')) AS nombre_completo,
              pe.cedula                                 AS cedula,
              po.fecha_registro                         AS fecha_registro
            FROM postulante po
            JOIN persona pe        ON pe.id_persona = po.id_persona
            JOIN hoja_de_vida hv   ON hv.id_postulante = po.id_postulante
            WHERE hv.id_hoja = ?
            LIMIT 1
        """;

        PostulanteInfoDto info = jdbc.query(sql, rs -> {
            if (!rs.next()) return null;
            var d = new PostulanteInfoDto();
            d.setIdHoja(rs.getLong("id_hoja"));
            d.setNumeroRegistro(rs.getString("numero_registro"));
            d.setEstado(rs.getString("estado"));
            Object comp = rs.getObject("completitud");
            d.setCompletitud(comp == null ? 0 : ((Number) comp).intValue());
            d.setNombreCompleto(rs.getString("nombre_completo"));
            d.setCedula(rs.getString("cedula"));
            var fr = rs.getDate("fecha_registro");
            d.setFechaRegistro(fr != null ? fr.toLocalDate() : null);
            return d;
        }, c.idHoja());

        if (info == null) {
            info = new PostulanteInfoDto();
            info.setIdHoja(c.idHoja());
            info.setEstado("EN_PROCESO");
            info.setCompletitud(0);
        }

        m.addAttribute("titulo", "Hoja de vida");
        m.addAttribute("idHoja", c.idHoja());
        m.addAttribute("info", info);
        return "postulante/hoja_dashboard";
    }

    @GetMapping("/perfil")
    public String perfil(Authentication auth, Model m) {
        Long idUsuario = uRepo.findByUsername(auth.getName()).orElseThrow().getId();
        Persona personaExistente = pRepo.findByUsuarioId(idUsuario);
        if (personaExistente != null) return "redirect:/postulante";
        m.addAttribute("titulo", "Completar datos personales");
        m.addAttribute("persona", new Persona());
        return "postulante/perfil_form";
    }

    @PostMapping("/perfil")
    public String guardarPerfil(@RequestParam String cedula,
                                @RequestParam String nombre,
                                @RequestParam String apellido,
                                @RequestParam String telefono,
                                @RequestParam String direccion,
                                @RequestParam String genero,
                                @RequestParam String estadoCivil,
                                @RequestParam String nacionalidad,
                                @RequestParam String fechaNacimiento,
                                Authentication auth,
                                Model m,
                                RedirectAttributes ra) {
        Long idUsuario = uRepo.findByUsername(auth.getName()).orElseThrow().getId();
        try {
            String sql = "SELECT * FROM fn_upsert_perfil(?,?,?,?,?,?,?,?,?,?)";
            jdbc.query(sql, rs -> null,
                    idUsuario, cedula, nombre, apellido,
                    Date.valueOf(LocalDate.parse(fechaNacimiento)),
                    telefono, direccion, genero, estadoCivil, nacionalidad);
            ra.addFlashAttribute("swalIcon", "success");
            ra.addFlashAttribute("swalTitle", "Guardado");
            ra.addFlashAttribute("swalText", "Los datos se han completado con éxito.");
            return "redirect:/postulante";
        } catch (DataAccessException ex) {
            String msg = NestedExceptionUtils.getMostSpecificCause(ex).getMessage();
            m.addAttribute("titulo", "Completar datos personales");
            m.addAttribute("errorCedula", (msg != null && msg.contains("cedula_duplicada")) ? "La cédula ya está registrada por otro usuario." : "Error al guardar");
            m.addAttribute("cedula", cedula);
            m.addAttribute("nombre", nombre);
            m.addAttribute("apellido", apellido);
            m.addAttribute("telefono", telefono);
            m.addAttribute("direccion", direccion);
            m.addAttribute("genero", genero);
            m.addAttribute("estadoCivil", estadoCivil);
            m.addAttribute("nacionalidad", nacionalidad);
            m.addAttribute("fechaNacimiento", fechaNacimiento);
            return "postulante/perfil_form";
        }
    }

    @GetMapping("/info")
    public String info(Authentication auth, Model m,
                       @RequestParam(value = "ok", required = false) String ok) {
        var u = uRepo.findByUsername(auth.getName()).orElseThrow();
        String sql = """
            SELECT
              u.id_usuario, u.username,
              p.id_persona, COALESCE(p.cedula,'') cedula, COALESCE(p.nombre,'') nombre, COALESCE(p.apellido,'') apellido,
              COALESCE(p.telefono,'') telefono, COALESCE(p.direccion,'') direccion,
              p.fecha_nacimiento, COALESCE(p.genero,'') genero, COALESCE(p.estado_civil,'') estado_civil, COALESCE(p.nacionalidad,'') nacionalidad,
              po.id_postulante, COALESCE(po.numero_registro,'') numero_registro,
              hv.id_hoja, COALESCE(hv.estado,'EN_PROCESO') estado, COALESCE(hv.completitud_porcentaje,0) completitud,
              po.fecha_registro
            FROM usuario u
            LEFT JOIN persona p       ON p.id_usuario = u.id_usuario
            LEFT JOIN postulante po   ON po.id_persona = p.id_persona
            LEFT JOIN hoja_de_vida hv ON hv.id_postulante = po.id_postulante
            WHERE u.id_usuario = ?
            LIMIT 1
        """;
        PostulanteInfoDto info = jdbc.query(sql, rs -> {
            if (!rs.next()) return new PostulanteInfoDto();
            var d = new PostulanteInfoDto();
            d.setIdUsuario(rs.getLong("id_usuario"));
            d.setUsername(rs.getString("username"));
            d.setIdPersona((Long) rs.getObject("id_persona"));
            d.setCedula(rs.getString("cedula"));
            d.setNombre(rs.getString("nombre"));
            d.setApellido(rs.getString("apellido"));
            d.setTelefono(rs.getString("telefono"));
            d.setDireccion(rs.getString("direccion"));
            var fn = rs.getDate("fecha_nacimiento");
            d.setFechaNacimiento(fn != null ? fn.toLocalDate() : null);
            d.setGenero(rs.getString("genero"));
            d.setEstadoCivil(rs.getString("estado_civil"));
            d.setNacionalidad(rs.getString("nacionalidad"));
            d.setIdPostulante((Long) rs.getObject("id_postulante"));
            d.setNumeroRegistro(rs.getString("numero_registro"));
            d.setIdHoja((Long) rs.getObject("id_hoja"));
            d.setEstado(rs.getString("estado"));
            Object comp = rs.getObject("completitud");
            d.setCompletitud(comp == null ? 0 : ((Number) comp).intValue());
            var fr = rs.getDate("fecha_registro");
            d.setFechaRegistro(fr != null ? fr.toLocalDate() : null);
            d.setNombreCompleto((d.getNombre() == null ? "" : d.getNombre()) + " " + (d.getApellido() == null ? "" : d.getApellido()));
            return d;
        }, u.getId());
        m.addAttribute("titulo", "Información del postulante");
        m.addAttribute("info", info);
        m.addAttribute("OK", ok);
        return "postulante/info_form";
    }

    @PostMapping("/info")
    public String guardarInfo(@RequestParam String cedula,
                              @RequestParam String nombre,
                              @RequestParam String apellido,
                              @RequestParam(required = false) String telefono,
                              @RequestParam(required = false) String direccion,
                              @RequestParam String genero,
                              @RequestParam String estadoCivil,
                              @RequestParam String nacionalidad,
                              @RequestParam String fechaNacimiento,
                              @RequestParam(required = false) String numeroRegistro,
                              Authentication auth,
                              Model m,
                              RedirectAttributes ra) {
        var u = uRepo.findByUsername(auth.getName()).orElseThrow();
        try {
            String sql = "SELECT * FROM fn_upsert_perfil(?,?,?,?,?,?,?,?,?,?)";
            jdbc.query(sql, rs -> null,
                    u.getId(),
                    cedula, nombre, apellido,
                    (fechaNacimiento == null || fechaNacimiento.isBlank()) ? null : Date.valueOf(LocalDate.parse(fechaNacimiento)),
                    telefono, direccion, genero, estadoCivil, nacionalidad);
            if (numeroRegistro != null && !numeroRegistro.isBlank()) {
                jdbc.update("""
                    UPDATE postulante p
                       SET numero_registro = ?
                     WHERE p.id_persona = (SELECT id_persona FROM persona WHERE id_usuario = ?)
                """, numeroRegistro, u.getId());
            }
            ra.addFlashAttribute("swalIcon", "success");
            ra.addFlashAttribute("swalTitle", "Guardado");
            ra.addFlashAttribute("swalText", "Información actualizada.");
            return "redirect:/postulante/info";
        } catch (DataAccessException ex) {
            String msg = NestedExceptionUtils.getMostSpecificCause(ex).getMessage();
            m.addAttribute("error", msg != null ? msg : "Error al guardar");
            var back = new PostulanteInfoDto();
            back.setCedula(cedula); back.setNombre(nombre); back.setApellido(apellido);
            back.setTelefono(telefono); back.setDireccion(direccion);
            back.setGenero(genero); back.setEstadoCivil(estadoCivil); back.setNacionalidad(nacionalidad);
            back.setFechaNacimiento((fechaNacimiento == null || fechaNacimiento.isBlank()) ? null : LocalDate.parse(fechaNacimiento));
            back.setNumeroRegistro(numeroRegistro);
            m.addAttribute("info", back);
            return "postulante/info_form";
        }
    }

    /* =================== RESIDENCIA =================== */

    @GetMapping("/residencia")
    public String residencia(Authentication auth, Model model) {
        Long idUsuario = uRepo.findByUsername(auth.getName()).orElseThrow().getId();
        Persona p = pRepo.findByUsuarioId(idUsuario);
        if (p == null) throw new IllegalStateException("Persona no encontrada");

        Long selProv = null, selCanton = null, selParr = p.getIdParroquia();
        if (selParr != null) {
            var row = jdbc.queryForMap("""
                SELECT ca.id_canton, pr.id_provincia
                FROM public.parroquias pq
                JOIN public.cantones   ca ON ca.id_canton = pq.id_canton
                JOIN public.provincias pr ON pr.id_provincia = ca.id_provincia
                WHERE pq.id_parroquia = ?
            """, selParr);
            selCanton = ((Number) row.get("id_canton")).longValue();
            selProv = ((Number) row.get("id_provincia")).longValue();
        }

        var provincias = jdbc.queryForList("""
            SELECT pr.id_provincia AS id, pr.nombre AS nombre
            FROM public.provincias pr
            JOIN public.paises pa ON pa.id_pais = pr.id_pais
            WHERE upper(pa.nombre)='ECUADOR' AND pr.activo = true
            ORDER BY pr.nombre
        """);

        model.addAttribute("active", "pos-residencia");
        model.addAttribute("titulo", "Residencia y contactos");
        model.addAttribute("persona", p);
        model.addAttribute("provincias", provincias);
        model.addAttribute("selProvincia", selProv);
        model.addAttribute("selCanton", selCanton);
        model.addAttribute("selParroquia", selParr);
        return "postulante/residencia";
    }

    @PostMapping("/residencia")
    public String guardarResidencia(Authentication auth,
                                    @ModelAttribute("persona") Persona form,
                                    RedirectAttributes ra) {
        Long idUsuario = uRepo.findByUsername(auth.getName()).orElseThrow().getId();
        Persona p = pRepo.findByUsuarioId(idUsuario);
        if (p == null) throw new IllegalStateException("Persona no encontrada");

        p.setDireccion(form.getDireccion());
        p.setTelefono(form.getTelefono());
        p.setGenero(form.getGenero());
        p.setEstadoCivil(form.getEstadoCivil());
        p.setFechaNacimiento(form.getFechaNacimiento());
        p.setIdParroquia(form.getIdParroquia());
        pRepo.save(p);

        ra.addFlashAttribute("swalIcon", "success");
        ra.addFlashAttribute("swalTitle", "Guardado");
        ra.addFlashAttribute("ok", "Residencia y contactos actualizados");
        return "redirect:/postulante/hoja";
    }

    @GetMapping("/geo/provincias") @ResponseBody
    public List<Map<String, Object>> provincias() {
        return jdbc.queryForList("""
            SELECT pr.id_provincia AS id, pr.nombre
            FROM public.provincias pr
            JOIN public.paises pa ON pa.id_pais = pr.id_pais
            WHERE upper(pa.nombre)='ECUADOR' AND pr.activo = true
            ORDER BY pr.nombre
        """);
    }

    @GetMapping("/geo/cantones") @ResponseBody
    public List<Map<String, Object>> cantones(@RequestParam("provincia") Long idProv) {
        return jdbc.queryForList("""
            SELECT id_canton AS id, nombre
            FROM public.cantones
            WHERE id_provincia = ? AND activo = true
            ORDER BY nombre
        """, idProv);
    }

    @GetMapping("/geo/parroquias") @ResponseBody
    public List<Map<String, Object>> parroquias(@RequestParam("canton") Long idCanton) {
        return jdbc.queryForList("""
            SELECT id_parroquia AS id, nombre
            FROM public.parroquias
            WHERE id_canton = ? AND activo = true
            ORDER BY nombre
        """, idCanton);
    }

    /* =================== EDUCACIÓN =================== */

    @GetMapping("/educacion")
    public String educacion(Authentication a, Model m) {
        var c = ctx.ensure(a);
        List<FormacionAcademica> entidades = formRepo.findByIdHojaOrderByFechaInicioDesc(c.idHoja());
        List<Map<String, Object>> lista = entidades.stream().map(f -> {
            Map<String, Object> map = new HashMap<>();
            map.put("idFormacion", f.getIdFormacion());
            map.put("nivelAcademico", f.getNivelAcademico());
            map.put("area", f.getArea());
            map.put("documentoTitulo", f.getDocumentoPath());
            map.put("institucion", f.getInstitucion());
            map.put("pais", f.getPais());
            map.put("fechaInicio", f.getFechaInicio());
            map.put("fechaFin", f.getFechaFin());
            map.put("puntajeObtenido", f.getPuntajeObtenido());
            map.put("titulo", f.getTitulo());
            return map;
        }).collect(Collectors.toList());
        m.addAttribute("titulo", "Formación académica");
        m.addAttribute("lista", lista);
        m.addAttribute("idHoja", c.idHoja());
        return "postulante/educacion_lista";
    }

    @GetMapping("/educacion/nuevo")
    public String eduNuevo(@RequestParam Long idHoja, Model m) {
        var f = new FormacionAcademica();
        f.setIdHoja(idHoja);
        m.addAttribute("f", f);
        m.addAttribute("titulo", "Nueva formación");
        return "postulante/educacion_form";
    }

    @GetMapping("/educacion/{id}")
    public String eduEditar(@PathVariable Long id, Model m) {
        m.addAttribute("f", formRepo.findById(id).orElseThrow());
        m.addAttribute("titulo", "Editar formación");
        return "postulante/educacion_form";
    }

    @PostMapping("/educacion/guardar")
    public String eduGuardar(@ModelAttribute("f") FormacionAcademica f,
                             @RequestParam(value = "archivoTitulo", required = false) MultipartFile archivo,
                             @RequestParam("titulo") String titulo,
                             RedirectAttributes ra) {
        if (archivo != null && !archivo.isEmpty()) {
            try {
                String uploadDir = "uploads/formacion/";
                Files.createDirectories(Paths.get(uploadDir));
                String nombreArchivo = System.currentTimeMillis() + "_" + archivo.getOriginalFilename().replaceAll("[^a-zA-Z0-9\\.\\-_]", "_");
                String rutaCompleta = uploadDir + nombreArchivo;
                archivo.transferTo(Paths.get(rutaCompleta));
                f.setDocumentoPath(rutaCompleta);
            } catch (IOException e) {
                ra.addFlashAttribute("error", "Error al subir archivo: " + e.getMessage());
                return "redirect:/postulante/educacion";
            }
        }
        f.setTitulo(titulo);
        formRepo.save(f);
        ra.addFlashAttribute("swalIcon", "success");
        ra.addFlashAttribute("swalTitle", "Guardado");
        ra.addFlashAttribute("swalText", "Formación registrada.");
        return "redirect:/postulante/educacion";
    }

    @PostMapping("/educacion/{id}/eliminar")
    public String eduEliminar(@PathVariable Long id, RedirectAttributes ra) {
        formRepo.deleteById(id);
        ra.addFlashAttribute("swalIcon", "success");
        ra.addFlashAttribute("swalTitle", "Eliminado");
        ra.addFlashAttribute("swalText", "Registro eliminado.");
        return "redirect:/postulante/educacion";
    }

    /* =================== EXPERIENCIA PROFESIONAL =================== */

    @GetMapping("/exp-profesional/nuevo")
    public String nuevaExpProfesional(@RequestParam("idHoja") Long idHoja, Model model) {
        model.addAttribute("idHoja", idHoja);
        model.addAttribute("titulo", "Nueva experiencia laboral");
        model.addAttribute("instituciones", obtenerInstituciones());
        return "postulante/exp_prof_form";
    }

    @GetMapping("/exp-profesional")
    public String experiencia(Authentication a, Model m) {
        var c = ctx.ensure(a);
        var lista = jdbc.query("""
            SELECT id_experiencia,
                   cargo,
                   funciones,
                   tipo_experiencia,
                   institucion,
                   pais,
                   fecha_inicio,
                   fecha_fin,
                   actualmente_trabajando,
                   puntaje_obtenido
            FROM experiencia_laboral
            WHERE id_hoja = ?
            ORDER BY fecha_inicio DESC
        """, (rs, rowNum) -> {
            Map<String, Object> row = new HashMap<>();
            row.put("id_experiencia", rs.getLong("id_experiencia"));
            row.put("cargo", rs.getString("cargo"));
            row.put("funciones", rs.getString("funciones"));
            row.put("tipo_experiencia", rs.getString("tipo_experiencia"));
            row.put("institucion", rs.getString("institucion"));
            row.put("pais", rs.getString("pais"));
            row.put("fecha_inicio", rs.getDate("fecha_inicio"));
            row.put("fecha_fin", rs.getDate("fecha_fin"));
            row.put("actualmente_trabajando", rs.getBoolean("actualmente_trabajando"));
            row.put("puntaje_obtenido", rs.getDouble("puntaje_obtenido"));
            return row;
        }, c.idHoja());

        m.addAttribute("titulo", "Experiencia laboral");
        m.addAttribute("lista", lista);
        m.addAttribute("idHoja", c.idHoja());
        return "postulante/exp_prof_lista";
    }

    @PostMapping("/exp-profesional/guardar")
    public String guardarExperienciaProfesional(
            @RequestParam("idHoja") Long idHoja,
            @RequestParam("cargo") String cargo,
            @RequestParam("funciones") String funciones,
            @RequestParam("tipo_experiencia") String tipoExperiencia,
            @RequestParam(value = "id_institucion", required = false) Long idInstitucion,
            @RequestParam("pais") String pais,
            @RequestParam("fecha_inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam("fecha_fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam("actualmente_trabajando") boolean actualmenteTrabajando,
            @RequestParam("institucion") String institucionTexto,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String sql = "SELECT public.fn_insert_experiencia_laboral(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            jdbc.update(sql,
                    idHoja, cargo, funciones, tipoExperiencia,
                    (idInstitucion == null || idInstitucion == 0) ? null : idInstitucion,
                    fechaInicio, fechaFin, actualmenteTrabajando, institucionTexto, pais);
            redirectAttributes.addFlashAttribute("success", "Experiencia guardada correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ocurrió un error al guardar la experiencia.");
        }
        return "redirect:/postulante/exp-profesional?idHoja=" + idHoja;
    }

    /* =================== CERTIFICADOS =================== */

    @GetMapping("/certificados")
    public String certificados(Authentication a, Model m) {
        var c = ctx.ensure(a);
        m.addAttribute("idHoja", c.idHoja());
        var lista = jdbc.query("""
            SELECT c.id_certificado,
                   c.tipo_certificado,
                   c.titulo,
                   c.descripcion,
                   c.area,
                   c.nivel_academico,
                   c.id_institucion,
                   i.nombre AS nombre_institucion,
                   c.numero_certificado,
                   c.fecha_inicio,
                   c.fecha_fin,
                   c.fecha_emision,
                   c.fecha_vencimiento,
                   c.duracion_horas,
                   c.modalidad,
                   c.puntaje_obtenido,
                   c.documento_path,
                   c.evaluado,
                   c.fecha_registro
            FROM certificados c
            LEFT JOIN instituciones i ON c.id_institucion = i.id_institucion
            WHERE c.id_hoja = ? AND c.activo = true
            ORDER BY c.fecha_emision DESC NULLS LAST, c.fecha_registro DESC
        """, (rs, rowNum) -> {
            Map<String, Object> row = new HashMap<>();
            row.put("id_certificado", rs.getLong("id_certificado"));
            row.put("tipo_certificado", rs.getString("tipo_certificado"));
            row.put("titulo", rs.getString("titulo"));
            row.put("descripcion", rs.getString("descripcion"));
            row.put("area", rs.getString("area"));
            row.put("nivel_academico", rs.getString("nivel_academico"));
            row.put("id_institucion", rs.getObject("id_institucion"));
            row.put("nombre_institucion", rs.getString("nombre_institucion"));
            row.put("numero_certificado", rs.getString("numero_certificado"));
            row.put("modalidad", rs.getString("modalidad"));
            row.put("puntaje_obtenido", rs.getBigDecimal("puntaje_obtenido"));
            row.put("evaluado", rs.getBoolean("evaluado"));
            row.put("fecha_inicio", rs.getDate("fecha_inicio") != null ? rs.getDate("fecha_inicio").toLocalDate() : null);
            row.put("fecha_fin", rs.getDate("fecha_fin"));
            row.put("fecha_emision", rs.getDate("fecha_emision"));
            row.put("fecha_vencimiento", rs.getDate("fecha_vencimiento"));
            Integer duracionHoras = (Integer) rs.getObject("duracion_horas");
            row.put("duracion_horas", duracionHoras);
            String documentoPath = rs.getString("documento_path");
            row.put("ruta_archivo_pdf", documentoPath);
            String nombreArchivo = null;
            if (documentoPath != null && !documentoPath.isEmpty()) {
                nombreArchivo = documentoPath.substring(documentoPath.lastIndexOf("/") + 1);
            }
            row.put("nombre_archivo", nombreArchivo);
            return row;
        }, c.idHoja());
        m.addAttribute("titulo", "Certificados");
        m.addAttribute("lista", lista);
        return "postulante/certificados_form";
    }

    @GetMapping("/certificados/nuevo")
    public String nuevoCertificado(Authentication a, Model m) {
        var c = ctx.ensure(a);
        m.addAttribute("idHoja", c.idHoja());
        m.addAttribute("titulo", "Nuevo Certificado");
        var instituciones = jdbc.queryForList("""
            SELECT id_institucion, nombre
            FROM instituciones
            WHERE activo = true
            ORDER BY nombre
        """);
        m.addAttribute("instituciones", instituciones);
        return "postulante/certificados_lista";
    }

    @GetMapping("/certificados/{id}")
    public String editarCertificado(@PathVariable Long id, Authentication a, Model m, RedirectAttributes ra) {
        var c = ctx.ensure(a);
        m.addAttribute("idHoja", c.idHoja());
        m.addAttribute("titulo", "Editar Certificado");
        var certificado = jdbc.queryForMap("""
            SELECT * FROM certificados
            WHERE id_certificado = ? AND id_hoja = ? AND activo = true
        """, id, c.idHoja());
        m.addAttribute("certificado", certificado);
        var instituciones = jdbc.queryForList("""
            SELECT id_institucion, nombre
            FROM instituciones
            WHERE activo = true
            ORDER BY nombre
        """);
        m.addAttribute("instituciones", instituciones);
        return "postulante/certificados_form";
    }

    @PostMapping("/certificados/guardar")
    public String guardarCertificado(@RequestParam("idHoja") Long idHoja,
                                     @RequestParam("tipo_certificado") String tipoCertificado,
                                     @RequestParam("titulo") String titulo,
                                     @RequestParam(name = "id_institucion", required = false) Long idInstitucion,
                                     @RequestParam(name = "area", required = false) String area,
                                     @RequestParam(name = "nivel_academico", required = false) String nivelAcademico,
                                     @RequestParam(name = "duracion_horas", required = false) Integer duracionHoras,
                                     @RequestParam(name = "modalidad", required = false) String modalidad,
                                     @RequestParam(name = "numero_certificado", required = false) String numeroCertificado,
                                     @RequestParam(name = "fecha_inicio", required = false) String fechaInicio,
                                     @RequestParam(name = "fecha_fin", required = false) String fechaFin,
                                     @RequestParam(name = "fecha_emision", required = false) String fechaEmision,
                                     @RequestParam(name = "fecha_vencimiento", required = false) String fechaVencimiento,
                                     @RequestParam(name = "descripcion", required = false) String descripcion,
                                     @RequestParam(value = "archivo_pdf", required = false) MultipartFile archivoPdf,
                                     RedirectAttributes redirect) {
        try {
            LocalDate fIni = (fechaInicio != null && !fechaInicio.isEmpty()) ? LocalDate.parse(fechaInicio) : null;
            LocalDate fFin = (fechaFin != null && !fechaFin.isEmpty()) ? LocalDate.parse(fechaFin) : null;
            LocalDate fEmi = (fechaEmision != null && !fechaEmision.isEmpty()) ? LocalDate.parse(fechaEmision) : null;
            LocalDate fVen = (fechaVencimiento != null && !fechaVencimiento.isEmpty()) ? LocalDate.parse(fechaVencimiento) : null;
            Date dIni = (fIni == null) ? null : Date.valueOf(fIni);
            Date dFin = (fFin == null) ? null : Date.valueOf(fFin);
            Date dEmi = (fEmi == null) ? null : Date.valueOf(fEmi);
            Date dVen = (fVen == null) ? null : Date.valueOf(fVen);

            String documentoPath = null;
            if (archivoPdf != null && !archivoPdf.isEmpty()) {
                if (!"application/pdf".equals(archivoPdf.getContentType()) &&
                        !archivoPdf.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
                    redirect.addFlashAttribute("error", "Solo se permiten archivos PDF");
                    return "redirect:/postulante/certificados/nuevo";
                }
                if (archivoPdf.getSize() > 10 * 1024 * 1024) {
                    redirect.addFlashAttribute("error", "El archivo debe ser menor a 10MB");
                    return "redirect:/postulante/certificados/nuevo";
                }
                documentoPath = procesarArchivoPdf(archivoPdf, idHoja);
            }

            final String sql = """
                INSERT INTO certificados (
                    id_hoja, tipo_certificado, titulo, descripcion, area, nivel_academico,
                    id_institucion, numero_certificado, modalidad, duracion_horas,
                    fecha_inicio, fecha_fin, fecha_emision, fecha_vencimiento,
                    documento_path, fecha_registro, activo
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, true)
            """;

            jdbc.update(sql, idHoja, tipoCertificado, titulo, descripcion, area, nivelAcademico,
                    idInstitucion, numeroCertificado, modalidad, duracionHoras,
                    dIni, dFin, dEmi, dVen, documentoPath);

            redirect.addFlashAttribute("success", "Certificado guardado correctamente.");
        } catch (Exception e) {
            redirect.addFlashAttribute("error", "Error al guardar el certificado: " + e.getMessage());
        }
        return "redirect:/postulante/certificados";
    }

    private String procesarArchivoPdf(MultipartFile archivo, Long idHoja) throws IOException {
        String directorioBase = getUploadDir();
        Path baseUploadPath = Paths.get(directorioBase);
        if (!Files.exists(baseUploadPath)) Files.createDirectories(baseUploadPath);
        Path uploadPath = baseUploadPath.resolve("hoja_" + idHoja);
        if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);

        String nombreOriginal = archivo.getOriginalFilename();
        if (nombreOriginal == null || nombreOriginal.trim().isEmpty()) nombreOriginal = "certificado.pdf";
        String extension = nombreOriginal.contains(".") ? nombreOriginal.substring(nombreOriginal.lastIndexOf(".")) : ".pdf";
        String nombreArchivo = "cert_" + System.currentTimeMillis() + extension;

        Path rutaCompleta = uploadPath.resolve(nombreArchivo);
        Files.copy(archivo.getInputStream(), rutaCompleta, StandardCopyOption.REPLACE_EXISTING);
        return rutaCompleta.toString();
    }

    @Value("${app.upload.dir:${user.home}/certificados}")
    private String uploadDir;

    private String getUploadDir() {
        if (uploadDir == null || uploadDir.trim().isEmpty()) {
            String userHome = System.getProperty("user.home");
            uploadDir = userHome + "/certificados";
        }
        return uploadDir;
    }

    @GetMapping("/certificados/pdf/{id}")
    public ResponseEntity<Resource> verPdf(@PathVariable Long id, Authentication a) {
        try {
            var c = ctx.ensure(a);
            var certificado = jdbc.queryForMap("""
                SELECT documento_path
                FROM certificados
                WHERE id_certificado = ? AND id_hoja = ? AND activo = true
            """, id, c.idHoja());
            String documentoPath = (String) certificado.get("documento_path");
            if (documentoPath == null || documentoPath.isEmpty()) return ResponseEntity.notFound().build();

            Path path = Paths.get(documentoPath).normalize();
            Resource recurso = new UrlResource(path.toUri());
            if (recurso.exists() && recurso.isReadable()) {
                String nombreArchivo = path.getFileName().toString();
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nombreArchivo + "\"")
                        .body(recurso);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/certificados/{id}/eliminar")
    public String eliminarCertificado(@PathVariable Long id, Authentication a, RedirectAttributes ra) {
        try {
            var c = ctx.ensure(a);
            var certificado = jdbc.queryForMap("""
                SELECT documento_path
                FROM certificados
                WHERE id_certificado = ? AND id_hoja = ? AND activo = true
            """, id, c.idHoja());
            String documentoPath = (String) certificado.get("documento_path");

            int updated = jdbc.update("""
                UPDATE certificados
                SET activo = false, fecha_evaluacion = CURRENT_TIMESTAMP
                WHERE id_certificado = ? AND id_hoja = ?
            """, id, c.idHoja());

            if (updated > 0) {
                if (documentoPath != null && !documentoPath.isEmpty()) {
                    try { Files.deleteIfExists(Paths.get(documentoPath).normalize()); } catch (IOException ignore) {}
                }
                ra.addFlashAttribute("success", "Certificado eliminado correctamente.");
            } else {
                ra.addFlashAttribute("error", "No se encontró el certificado para eliminar.");
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error al eliminar el certificado: " + e.getMessage());
        }
        return "redirect:/postulante/certificados";
    }

    /* =================== ACCIONES AFIRMATIVAS (CONDICIÓN ESPECIAL) =================== */

    @GetMapping({"/condicion-especial", "/acciones-afirmativas"})
    public String verCondicionEspecial(Authentication auth, Model m) {
        var c = ctx.ensure(auth);

        Long idPostulante = jdbc.query(
                "SELECT po.id_postulante " +
                        "FROM public.usuario u JOIN public.postulante po ON po.id_usuario=u.id_usuario " +
                        "WHERE lower(u.username)=lower(?) LIMIT 1",
                ps -> ps.setString(1, auth.getName()),
                rs -> rs.next() ? rs.getLong(1) : null
        );

        Map<String,Object> accionesMap = new HashMap<>();
        if (idPostulante != null) {
            var opt = accionesRepo.findLastByIdPostulante(idPostulante);
            if (opt.isPresent()) {
                var aa = opt.get();
                accionesMap.put("porcentaje_discapacidad", aa.getPorcentajeDiscapacidad());
                accionesMap.put("persona_discapacitada", aa.getPersonaDiscapacitada());
                accionesMap.put("madre_cabecera_familia", aa.getMadreCabeceraFamilia());
                accionesMap.put("residente_zona_rural", aa.getResidenteZonaRural());
                accionesMap.put("resisdente_zona_rural", aa.getResidenteZonaRural());
                accionesMap.put("certificado_conadis", aa.getCertificadoConadis());
                accionesMap.put("certificado_movilidad_humana", aa.getCertificadoMovilidadHumana());
                accionesMap.put("genero", aa.getGenero());
                accionesMap.put("ecuatoriano_exterior", aa.getEcuatorianoExterior());
            }
        }

        m.addAttribute("titulo", "Condición especial");
        m.addAttribute("acciones", accionesMap);
        m.addAttribute("idPostulante", idPostulante);
        return "postulante/condicion_especial_lista";
    }
    @GetMapping("/condicion-especial/editar")
    public String editarCondicionEspecial(Authentication auth, Model m) {
        var c = ctx.ensure(auth);
        Map<String, Object> accionesMap = new HashMap<>();
        try {
            Map<String, Object> row = jdbc.queryForMap("""
            SELECT
                id_accion_afirmativa AS id,
                porcentaje_discapacidad,
                persona_discapacitada,
                madre_cabecera_familia,
                residente_zona_rural,
                certificado_conadis,
                certificado_movilidad_humana,
                genero,
                ecuatoriano_exterior
            FROM acciones_afirmativas
            WHERE id_postulante = (
                SELECT po.id_postulante
                FROM postulante po
                WHERE po.id_persona = (SELECT p.id_persona FROM persona p WHERE p.id_usuario = ?)
                LIMIT 1
            ) AND activo = true
            LIMIT 1
        """, c.idUsuario());
            accionesMap.putAll(row);
        } catch (DataAccessException ignored) {
            // sin registro previo: se envía vacío para crear uno nuevo
        }

        m.addAttribute("titulo", "Editar / Agregar condición especial");
        m.addAttribute("acciones", accionesMap);
        return "postulante/condicion_especial_form";
    }

    // Form (alias adicionales)
    @GetMapping({"/acciones-afirmativas/form", "/condicion-especial/form"})
    public String accionesAfirmativasForm(Authentication auth,
                                          @RequestParam(value = "idPostulante", required = false) Long idPostulante,
                                          Model m,
                                          RedirectAttributes ra) {
        if (idPostulante == null) {
            idPostulante = jdbc.query(
                    "SELECT po.id_postulante " +
                            "FROM public.usuario u JOIN public.postulante po ON po.id_usuario=u.id_usuario " +
                            "WHERE lower(u.username)=lower(?) LIMIT 1",
                    ps -> ps.setString(1, auth.getName()),
                    rs -> rs.next() ? rs.getLong(1) : null
            );
        }

        if (idPostulante == null) {
            ra.addFlashAttribute("err", "No existe postulante para este usuario.");
            return "redirect:/postulante/hoja";
        }

        Map<String, Object> acciones;
        try {
            acciones = jdbc.queryForMap("""
            SELECT
                id_accion_afirmativa AS id,
                porcentaje_discapacidad,
                persona_discapacitada,
                madre_cabecera_familia,
                residente_zona_rural,
                certificado_conadis,
                certificado_movilidad_humana,
                genero,
                ecuatoriano_exterior
            FROM acciones_afirmativas
            WHERE id_postulante = ? AND activo = true
            LIMIT 1
        """, idPostulante);
        } catch (DataAccessException ex) {
            acciones = Collections.emptyMap();
        }

        m.addAttribute("titulo", "Condición especial");
        m.addAttribute("acciones", acciones);
        m.addAttribute("idPostulante", idPostulante);
        return "postulante/condicion_especial_form";
    }

    @GetMapping("/acciones-afirmativas/archivo/{tipo}")
    public ResponseEntity<Resource> servirArchivoAcciones(@PathVariable String tipo,
                                                          @RequestParam(value = "idPostulante", required = false) Long idPostulanteParam,
                                                          Authentication auth) {
        var c = ctx.ensure(auth);
        Long idPostulante = idPostulanteParam;
        if (idPostulante == null) {
            idPostulante = jdbc.query(
                    "SELECT po.id_postulante FROM public.usuario u JOIN public.postulante po ON po.id_usuario=u.id_usuario WHERE lower(u.username)=lower(?) LIMIT 1",
                    ps -> ps.setString(1, auth.getName()),
                    rs -> rs.next() ? rs.getLong(1) : null
            );
        }
        if (idPostulante == null) return ResponseEntity.notFound().build();

        try {
            Map<String, Object> row = jdbc.queryForMap("""
                SELECT certificado_conadis, certificado_movilidad_humana
                FROM acciones_afirmativas
                WHERE id_postulante = ? AND activo = true
                LIMIT 1
            """, idPostulante);

            String ruta = switch (tipo.toLowerCase()) {
                case "conadis" -> (String) row.get("certificado_conadis");
                case "movilidad", "movilidad_humana" -> (String) row.get("certificado_movilidad_humana");
                default -> null;
            };
            if (ruta == null || ruta.isBlank()) return ResponseEntity.notFound().build();

            Path file = Paths.get(ruta).normalize();
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) return ResponseEntity.notFound().build();

            String nombre = file.getFileName().toString();
            String disposition = "inline; filename=\"" + nombre + "\"";
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                    .body(resource);
        } catch (Exception ex) {
            log.error("Error sirviendo archivo acciones afirmativas", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping({
            "/acciones-afirmativas/guardar",
            "/condicion-especial/guardar"
    })
    public String guardarAccionAfirmativa(@ModelAttribute AccionesAfirmativas acciones,
                                          BindingResult br,
                                          @RequestParam(value = "certificado_conadis", required = false) MultipartFile certificadoConadis,
                                          @RequestParam(value = "certificado_movilidad_humana", required = false) MultipartFile certificadoMovilidad,
                                          Authentication auth,
                                          RedirectAttributes ra,
                                          HttpServletRequest request) {
        log.info("Request parameters: {}", request.getParameterMap());
        if (br.hasErrors()) log.warn("Binding errors: {}", br);

        Long idPostulante = acciones.getIdPostulante();
        if (idPostulante == null) {
            idPostulante = jdbc.query(
                    "SELECT po.id_postulante FROM public.usuario u JOIN public.postulante po ON po.id_usuario=u.id_usuario WHERE lower(u.username)=lower(?) LIMIT 1",
                    ps -> ps.setString(1, auth.getName()),
                    rs -> rs.next() ? rs.getLong(1) : null
            );
        }
        if (idPostulante == null) {
            ra.addFlashAttribute("err", "No existe postulante para este usuario.");
            return "redirect:/postulante/hoja";
        }

        try {
            accionAfirmativaService.save(idPostulante, acciones, certificadoConadis, certificadoMovilidad);
            ra.addFlashAttribute("msg", "Condición especial guardada.");
        } catch (Exception e) {
            String detalle = NestedExceptionUtils.getMostSpecificCause(e).getMessage();
            log.error("Error guardando condición especial", e);
            ra.addFlashAttribute("err", "Error guardando condición especial: " + (detalle != null ? detalle : e.getMessage()));
        }
        return "redirect:/postulante/acciones-afirmativas";
    }

    /* =================== RECONOCIMIENTOS =================== */

    @GetMapping("/reconocimientos")
    public String listarReconocimientos(Authentication auth, Model m) {
        var c = ctx.ensure(auth);
        Long idHoja = c.idHoja();
        List<Reconocimiento> lista = reconocimientosRepo.findByIdHojaAndActivoTrue(idHoja);
        m.addAttribute("titulo", "Reconocimientos");
        m.addAttribute("reconocimientos", lista);
        m.addAttribute("idHoja", idHoja);
        return "postulante/reconocimientos_lista";
    }

    // Guardar reconocimiento con validación
    @PostMapping("/reconocimientos/guardar")
    public String guardarReconocimiento(@RequestParam("nombre") String nombre,
                                        @RequestParam(value = "tipo", required = false) String tipo,
                                        @RequestParam(value = "ambito", required = false) String ambito,
                                        @RequestParam(value = "fechaObtencion", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaObtencion,
                                        @RequestParam(value = "documento", required = false) MultipartFile documento,
                                        Authentication auth,
                                        RedirectAttributes ra) {

        var c = ctx.ensure(auth);
        Long idHoja = c.idHoja();

        if (ambito != null) {
            ambito = ambito.trim().toUpperCase();
            if (ambito.isEmpty()) ambito = null;
        }
        if (tipo != null) {
            tipo = tipo.trim().toUpperCase();
            if (tipo.isEmpty()) tipo = null;
        }

        if (ambito != null && !AMBITOS_VALIDOS.contains(ambito)) {
            ra.addFlashAttribute("warn", "Ámbito no válido ('" + ambito + "'). Se guardará vacío. Valores válidos: " + AMBITOS_VALIDOS);
            ambito = null;
        }
        if (tipo != null && !TIPOS_VALIDOS.contains(tipo)) {
            ra.addFlashAttribute("warnTipo", "Tipo no válido ('" + tipo + "'). Se guardará vacío. Valores válidos: " + TIPOS_VALIDOS);
            tipo = null;
        }

        if (documento != null && !documento.isEmpty()) {
            String contentType = documento.getContentType();
            if (contentType == null || !"application/pdf".equals(contentType)) {
                ra.addFlashAttribute("err", "Solo se permiten archivos PDF.");
                return "redirect:/postulante/reconocimientos";
            }
            long maxSize = 5L * 1024 * 1024;
            if (documento.getSize() > maxSize) {
                ra.addFlashAttribute("err", "Archivo demasiado grande. Máx 5MB.");
                return "redirect:/postulante/reconocimientos";
            }
        }

        String rutaGuardada = null;
        try {
            if (documento != null && !documento.isEmpty()) {
                String base = getUploadDir();
                Path basePath = Paths.get(base).resolve("reconocimientos");
                if (!Files.exists(basePath)) Files.createDirectories(basePath);
                Path hojaPath = basePath.resolve("hoja_" + idHoja);
                if (!Files.exists(hojaPath)) Files.createDirectories(hojaPath);

                String safeName = System.currentTimeMillis() + "_" + documento.getOriginalFilename().replaceAll("[^a-zA-Z0-9\\.\\-_]", "_");
                Path target = hojaPath.resolve(safeName);
                documento.transferTo(target);
                rutaGuardada = target.toString();
            }

            Reconocimiento r = Reconocimiento.builder()
                    .idHoja(idHoja)
                    .nombre(nombre)
                    .tipo(tipo)
                    .ambito(ambito)
                    .fechaObtencion(fechaObtencion)
                    .documentoPath(rutaGuardada)
                    .puntajeObtenido(0.0)
                    .evaluado(false)
                    .fechaRegistro(LocalDateTime.now())
                    .activo(true)
                    .build();

            reconocimientosRepo.save(r);
            ra.addFlashAttribute("msg", "Reconocimiento guardado.");
        } catch (DataIntegrityViolationException dive) {
            log.warn("Violación integridad al guardar reconocimiento", dive);
            ra.addFlashAttribute("err", "Violación integridad al guardar reconocimiento. Revisa los campos.");
        } catch (Exception ex) {
            log.error("Error guardar reconocimiento", ex);
            ra.addFlashAttribute("err", "Error guardando reconocimiento: " + NestedExceptionUtils.getMostSpecificCause(ex).getMessage());
        }

        return "redirect:/postulante/reconocimientos";
    }

    @GetMapping("/reconocimientos/eliminar/{id}")
    public String eliminarReconocimiento(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        var c = ctx.ensure(auth);
        Long idHoja = c.idHoja();
        Optional<Reconocimiento> opt = reconocimientosRepo.findById(id);
        if (opt.isPresent()) {
            Reconocimiento r = opt.get();
            if (!Objects.equals(r.getIdHoja(), idHoja)) {
                ra.addFlashAttribute("err", "No autorizado.");
                return "redirect:/postulante/reconocimientos";
            }
            r.setActivo(false);
            reconocimientosRepo.save(r);
            try {
                if (r.getDocumentoPath() != null) {
                    Path p = Paths.get(r.getDocumentoPath()).normalize();
                    Files.deleteIfExists(p);
                }
            } catch (Exception ignore) {}
            ra.addFlashAttribute("msg", "Reconocimiento eliminado.");
        } else {
            ra.addFlashAttribute("err", "Reconocimiento no encontrado.");
        }
        return "redirect:/postulante/reconocimientos";
    }

    @GetMapping("/reconocimientos/archivo/{id}")
    public ResponseEntity<Resource> descargarReconocimientoArchivo(@PathVariable Long id, Authentication auth) {
        var c = ctx.ensure(auth);
        Long idHoja = c.idHoja();
        Optional<Reconocimiento> opt = reconocimientosRepo.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Reconocimiento r = opt.get();
        if (!Objects.equals(r.getIdHoja(), idHoja)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        String ruta = r.getDocumentoPath();
        if (ruta == null || ruta.isBlank()) return ResponseEntity.notFound().build();

        try {
            Path file = Paths.get(ruta).normalize();
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) return ResponseEntity.notFound().build();

            String nombre = file.getFileName().toString();
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nombre + "\"")
                    .body(resource);
        } catch (MalformedURLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /* =================== PUBLICACIONES =================== */

    @GetMapping("/publicaciones")
    public String listarPublicaciones(Authentication auth, Model m) {
        var c = ctx.ensure(auth);
        Long idHoja = c.idHoja();
        var lista = jdbc.query("""
            SELECT id_publicacion,
                   titulo,
                   coautores   AS autores,
                   revista_editorial AS revista,
                   fecha_publicacion,
                   tipo_de_publicacion AS descripcion,
                   url,
                   autor_principal,
                   fecha_registro
            FROM publicaciones
            WHERE id_hoja = ? AND activo = true
            ORDER BY fecha_publicacion DESC NULLS LAST, fecha_registro DESC
        """, (rs, rowNum) -> {
            Map<String, Object> row = new HashMap<>();
            row.put("id_publicacion", rs.getLong("id_publicacion"));
            row.put("titulo", rs.getString("titulo"));
            row.put("autores", rs.getString("autores"));
            row.put("revista", rs.getString("revista"));
            row.put("descripcion", rs.getString("descripcion"));
            row.put("fecha_publicacion", rs.getDate("fecha_publicacion") != null ? rs.getDate("fecha_publicacion").toLocalDate() : null);
            String docUrl = rs.getString("url");
            row.put("url", docUrl);
            String nombreArchivo = (docUrl != null && !docUrl.isEmpty()) ? Paths.get(docUrl).getFileName().toString() : null;
            row.put("nombre_archivo", nombreArchivo);
            row.put("autor_principal", rs.getObject("autor_principal"));
            return row;
        }, idHoja);

        Map<String, Object> accionesMap = new HashMap<>();
        try {
            Map<String, Object> row = jdbc.queryForMap("""
                SELECT
                    porcentaje_discapacidad,
                    persona_discapacitada,
                    madre_cabecera_familia,
                    residente_zona_rural,
                    certificado_conadis,
                    certificado_movilidad_humana,
                    genero,
                    ecuatoriano_exterior
                FROM acciones_afirmativas
                WHERE id_postulante = (
                    SELECT po.id_postulante
                    FROM postulante po
                    WHERE po.id_persona = (SELECT p.id_persona FROM persona p WHERE p.id_usuario = ?)
                    LIMIT 1
                ) AND activo = true
                LIMIT 1
            """, c.idUsuario());
            accionesMap.put("porcentaje_discapacidad", row.get("porcentaje_discapacidad"));
            accionesMap.put("persona_discapacitada", row.get("persona_discapacitada"));
            accionesMap.put("madre_cabecera_familia", row.get("madre_cabecera_familia"));
            accionesMap.put("residente_zona_rural", row.get("residente_zona_rural"));
            accionesMap.put("resisdente_zona_rural", row.get("residente_zona_rural"));
            accionesMap.put("certificado_conadis", row.get("certificado_conadis"));
            accionesMap.put("certificado_movilidad_humana", row.get("certificado_movilidad_humana"));
            accionesMap.put("genero", row.get("genero"));
            accionesMap.put("ecuatoriano_exterior", row.get("ecuatoriano_exterior"));
        } catch (DataAccessException ex) {
            log.debug("No hay acciones afirmativas para el postulante (idHoja={})", idHoja);
        }

        m.addAttribute("titulo", "Publicaciones");
        m.addAttribute("publicaciones", lista);
        m.addAttribute("idHoja", idHoja);
        m.addAttribute("acciones", accionesMap);
        return "postulante/publicaciones_lista";
    }

    @GetMapping("/publicaciones/nuevo")
    public String nuevoPublicacion(@RequestParam("idHoja") Long idHoja, Model m) {
        PublicacionDto dto = new PublicacionDto();
        dto.setIdHoja(idHoja);
        m.addAttribute("publicacion", dto);
        m.addAttribute("revistas", obtenerRevistas());
        m.addAttribute("usuarios", obtenerUsuariosEvaluadores());
        m.addAttribute("titulo", "Nueva publicación");
        return "postulante/publicacion_form";
    }

    @GetMapping("/publicaciones/{id}/editar")
    public String editarPublicacion(@PathVariable Long id, Authentication auth, Model m, RedirectAttributes ra) {
        var c = ctx.ensure(auth);
        try {
            var map = jdbc.queryForMap("SELECT * FROM publicaciones WHERE id_publicacion = ? AND id_hoja = ? AND activo = true", id, c.idHoja());
            PublicacionDto dto = mapToDto(map);
            m.addAttribute("publicacion", dto);
            m.addAttribute("titulo", "Editar publicación");
            m.addAttribute("revistas", obtenerRevistas());
            m.addAttribute("usuarios", obtenerUsuariosEvaluadores());
            m.addAttribute("idPublicacion", id);
            return "postulante/publicacion_form";
        } catch (DataAccessException ex) {
            ra.addFlashAttribute("err", "Publicación no encontrada o no autorizada.");
            return "redirect:/postulante/publicaciones";
        }
    }

    @PostMapping("/publicaciones/guardar")
    public String guardarPublicacion(@RequestParam(value = "idPublicacion", required = false) Long idPublicacion,
                                     @RequestParam("idHoja") Long idHoja,
                                     @RequestParam("titulo") String titulo,
                                     @RequestParam(value = "autores", required = false) String autores,
                                     @RequestParam(value = "id_revista", required = false) Long idRevista,
                                     @RequestParam(value = "revista_editorial", required = false) String revistaEditorial,
                                     @RequestParam(value = "fechaPublicacion", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaPublicacion,
                                     @RequestParam(value = "tipo_publicacion", required = false) String tipoPublicacionParam,
                                     @RequestParam(value = "descripcion", required = false) String descripcion,
                                     @RequestParam(value = "archivo", required = false) MultipartFile archivo,
                                     @RequestParam(value = "issn", required = false) String issn,
                                     @RequestParam(value = "isbn", required = false) String isbn,
                                     @RequestParam(value = "editorial", required = false) String editorial,
                                     @RequestParam(value = "doi", required = false) String doi,
                                     @RequestParam(value = "volumen", required = false) String volumen,
                                     @RequestParam(value = "numero", required = false) String numero,
                                     @RequestParam(value = "paginas", required = false) String paginas,
                                     @RequestParam(value = "autorPrincipal", required = false) String autorPrincipalRaw,
                                     Authentication auth,
                                     RedirectAttributes ra) {
        var c = ctx.ensure(auth);
        if (!Objects.equals(c.idHoja(), idHoja)) { ra.addFlashAttribute("err", "IdHoja inválido."); return "redirect:/postulante/publicaciones"; }
        if (titulo == null || titulo.isBlank()) { ra.addFlashAttribute("err", "El título es obligatorio."); return "redirect:/postulante/publicaciones"; }

        Boolean autorPrincipalFlag = Boolean.FALSE;
        if (autorPrincipalRaw != null) {
            String v = autorPrincipalRaw.trim().toLowerCase();
            autorPrincipalFlag = v.equals("true") || v.equals("on") || v.equals("1");
        }

        if (archivo != null && !archivo.isEmpty()) {
            String ct = archivo.getContentType();
            String name = archivo.getOriginalFilename() == null ? "" : archivo.getOriginalFilename().toLowerCase();
            if (ct == null || (!"application/pdf".equals(ct) && !name.endsWith(".pdf"))) {
                ra.addFlashAttribute("err", "Solo archivos PDF permitidos.");
                return "redirect:/postulante/publicaciones";
            }
            if (archivo.getSize() > 10L * 1024 * 1024) {
                ra.addFlashAttribute("err", "PDF demasiado grande (máx 10MB).");
                return "redirect:/postulante/publicaciones";
            }
        }

        final Set<String> TIPOS_PERMITIDOS = Set.of("ARTICULO","CAPITULO","LIBRO","PONENCIA","TESIS","OTRO");
        String tipoPublicacion = null;
        if (tipoPublicacionParam != null && !tipoPublicacionParam.isBlank()) {
            String t = tipoPublicacionParam.trim().toUpperCase();
            if (TIPOS_PERMITIDOS.contains(t)) tipoPublicacion = t;
            else { ra.addFlashAttribute("warnTipo", "Tipo inválido. Válidos: " + TIPOS_PERMITIDOS); tipoPublicacion = null; }
        }

        try {
            Publicacion existing = null;
            if (idPublicacion != null) {
                existing = publicacionRepo.findById(idPublicacion).orElse(null);
                if (existing != null && !Objects.equals(existing.getIdHoja(), idHoja)) {
                    ra.addFlashAttribute("err", "No autorizado para editar.");
                    return "redirect:/postulante/publicaciones";
                }
            }

            String nuevaUrl = null;
            if (archivo != null && !archivo.isEmpty()) {
                Path base = getPublicacionesBasePath();
                if (!Files.exists(base)) Files.createDirectories(base);
                Path hojaPath = base.resolve("hoja_" + idHoja);
                if (!Files.exists(hojaPath)) Files.createDirectories(hojaPath);

                String original = archivo.getOriginalFilename() == null ? "publicacion.pdf" : archivo.getOriginalFilename();
                String safe = System.currentTimeMillis() + "_" + original.replaceAll("[^a-zA-Z0-9\\.\\-_]", "_");
                Path target = hojaPath.resolve(safe);
                Files.copy(archivo.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

                if (existing != null && existing.getUrl() != null && !existing.getUrl().isBlank()) {
                    try { Files.deleteIfExists(Paths.get(existing.getUrl())); } catch (Exception ignore) {}
                }
                nuevaUrl = target.toString();
            }

            Publicacion toSave;
            if (existing != null) {
                toSave = existing;
                toSave.setTitulo(titulo);
                toSave.setCoautores(autores);
                toSave.setRevistaEditorial(revistaEditorial);
                toSave.setEditorial(editorial);
                toSave.setIdRevista(idRevista);
                toSave.setFechaPublicacion(fechaPublicacion);
                toSave.setTipoPublicacion(tipoPublicacion);
                toSave.setTipoDePublicacion(descripcion);
                toSave.setIssn(issn);
                toSave.setIsbn(isbn);
                toSave.setDoi(doi);
                toSave.setVolumen(volumen);
                toSave.setNumero(numero);
                toSave.setPaginas(paginas);
                if (nuevaUrl != null) toSave.setUrl(nuevaUrl);
                toSave.setAutorPrincipal(autorPrincipalFlag);
                if (toSave.getFechaRegistro() == null) toSave.setFechaRegistro(LocalDateTime.now());
                toSave.setActivo(Boolean.TRUE);
            } else {
                toSave = new Publicacion();
                toSave.setIdHoja(idHoja);
                toSave.setTitulo(titulo);
                toSave.setCoautores(autores);
                toSave.setRevistaEditorial(revistaEditorial);
                toSave.setEditorial(editorial);
                toSave.setIdRevista(idRevista);
                toSave.setFechaPublicacion(fechaPublicacion);
                toSave.setTipoPublicacion(tipoPublicacion);
                toSave.setTipoDePublicacion(descripcion);
                toSave.setIssn(issn);
                toSave.setIsbn(isbn);
                toSave.setDoi(doi);
                toSave.setVolumen(volumen);
                toSave.setNumero(numero);
                toSave.setPaginas(paginas);
                toSave.setUrl(nuevaUrl);
                toSave.setAutorPrincipal(autorPrincipalFlag);
                toSave.setFechaRegistro(LocalDateTime.now());
                toSave.setActivo(Boolean.TRUE);
            }

            publicacionRepo.save(toSave);
            ra.addFlashAttribute("msg", "Publicación guardada correctamente.");
            return "redirect:/postulante/publicaciones";
        } catch (IOException ioex) {
            log.error("Error guardando archivo de publicación", ioex);
            ra.addFlashAttribute("err", "Error al guardar el archivo: " + ioex.getMessage());
            return "redirect:/postulante/publicaciones";
        } catch (Exception ex) {
            log.error("Error guardando publicación", ex);
            String msg = NestedExceptionUtils.getMostSpecificCause(ex).getMessage();
            ra.addFlashAttribute("err", "Error guardando publicación: " + (msg != null ? msg : ex.getMessage()));
            return "redirect:/postulante/publicaciones";
        }
    }

    @GetMapping("/publicaciones/archivo/{id}")
    public ResponseEntity<Resource> descargarArchivoPublicacion(@PathVariable Long id,
                                                                Authentication auth,
                                                                @RequestParam(value = "download", required = false) Integer download) {
        var c = ctx.ensure(auth);
        Long idHoja = c.idHoja();
        try {
            var map = jdbc.queryForMap(
                    "SELECT url, id_hoja FROM publicaciones WHERE id_publicacion = ? AND activo = true", id);
            Long dbIdHoja = ((Number) map.get("id_hoja")).longValue();
            if (!Objects.equals(dbIdHoja, idHoja)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

            String ruta = (String) map.get("url");
            if (ruta == null || ruta.isBlank()) return ResponseEntity.notFound().build();

            Path file = Paths.get(ruta).normalize();
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) return ResponseEntity.notFound().build();

            String nombre = file.getFileName().toString();
            String disposition = (download != null && download == 1)
                    ? "attachment; filename=\"" + nombre + "\""
                    : "inline; filename=\"" + nombre + "\"";

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                    .body(resource);
        } catch (Exception e) {
            log.error("Error sirviendo archivo publicación", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/publicaciones/{id}/eliminar")
    public String eliminarPublicacion(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        var c = ctx.ensure(auth);
        Long idHoja = c.idHoja();
        try {
            var map = jdbc.queryForMap("SELECT id_hoja, url FROM publicaciones WHERE id_publicacion = ? AND activo = true", id);
            Long dbIdHoja = ((Number) map.get("id_hoja")).longValue();
            if (!Objects.equals(dbIdHoja, idHoja)) {
                ra.addFlashAttribute("err", "No autorizado.");
                return "redirect:/postulante/publicaciones";
            }
            int updated = jdbc.update("UPDATE publicaciones SET activo = false WHERE id_publicacion = ? AND id_hoja = ?", id, idHoja);
            if (updated > 0) {
                String ruta = (String) map.get("url");
                if (ruta != null && !ruta.isBlank()) {
                    try { Files.deleteIfExists(Paths.get(ruta)); } catch (IOException ignore) {}
                }
                ra.addFlashAttribute("msg", "Publicación eliminada.");
            } else {
                ra.addFlashAttribute("err", "No se pudo eliminar la publicación.");
            }
        } catch (DataAccessException ex) {
            ra.addFlashAttribute("err", "Publicación no encontrada.");
        }
        return "redirect:/postulante/publicaciones";
    }

    /* =================== CONVOCATORIAS / POSTULACIONES =================== */

    @GetMapping("/convocatorias")
    public String convs(Authentication auth, Model m) {
        m.addAttribute("titulo", "Convocatorias activas");
        String user = auth.getName();
        var convocatorias = jdbc.queryForList("""
            SELECT  v.id_convocatoria,
                    v.titulo,
                    v.descripcion,
                    v.fecha_inicio,
                    v.fecha_fin
            FROM    v_convocatorias_publicadas v
            WHERE NOT EXISTS (
                SELECT 1
                FROM   public.postulaciones p
                JOIN   public.postulante po ON po.id_postulante = p.id_postulante
                JOIN   public.usuario       u  ON u.id_usuario     = po.id_usuario
                WHERE  p.id_convocatoria = v.id_convocatoria
                AND    lower(u.username) = lower(?)
            )
            ORDER BY v.fecha_inicio DESC
        """, user);
        m.addAttribute("convocatorias", convocatorias);
        return "postulante/convocatorias_lista";
    }

    @PostMapping("/convocatorias/{id}/postular")
    public String postular(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        Long idPostulante = jdbc.query(
                "SELECT po.id_postulante FROM public.usuario u JOIN public.postulante po ON po.id_usuario=u.id_usuario WHERE lower(u.username)=lower(?) LIMIT 1",
                ps -> ps.setString(1, auth.getName()),
                rs -> rs.next() ? rs.getLong(1) : null
        );
        if (idPostulante == null) { ra.addFlashAttribute("err","No existe postulante para este usuario."); return "redirect:/postulante/convocatorias"; }

        Boolean ok = jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM public.convocatorias 
                               WHERE id_convocatoria=? 
                                 AND UPPER(estado) IN ('APROBADA','PUBLICADA','ACEPTADA'))
                """, Boolean.class, id);
        if (Boolean.FALSE.equals(ok)) { ra.addFlashAttribute("err","Convocatoria no disponible para postulación."); return "redirect:/postulante/convocatorias"; }

        int rows = jdbc.update("""
                INSERT INTO public.postulaciones(id_postulante,id_convocatoria,fecha_postulacion,estado)
                VALUES (?, ?, NOW(), 'REGISTRADA')
                ON CONFLICT (id_postulante,id_convocatoria) DO NOTHING
        """, idPostulante, id);
        ra.addFlashAttribute("msg", rows == 0 ? "Ya estabas postulado." : "Postulación registrada.");
        return "redirect:/postulante/convocatorias";
    }

    @GetMapping("/postulaciones")
    public String misPostulaciones(Authentication auth, Model m) {
        m.addAttribute("titulo","Mis postulaciones");
        Long idPostulante = jdbc.query(
                "SELECT po.id_postulante FROM public.usuario u JOIN public.postulante po ON po.id_usuario=u.id_usuario WHERE lower(u.username)=lower(?) LIMIT 1",
                ps -> ps.setString(1, auth.getName()),
                rs -> rs.next() ? rs.getLong(1) : null
        );
        var rows = (idPostulante == null) ? List.<Map<String,Object>>of()
                : jdbc.queryForList("SELECT * FROM public.fn_postulaciones_por_postulante(?::bigint)", idPostulante);
        m.addAttribute("postulaciones", rows);
        return "postulante/postulaciones_lista";
    }

    @GetMapping("/postulaciones/{id}")
    public String verPostulacion(@PathVariable Long id, Authentication auth, Model m) {
        m.addAttribute("titulo", "Detalle de postulación");
        var rows = jdbc.queryForList("SELECT * FROM public.fn_postulacion_por_id(?::bigint)", id);
        m.addAttribute("postulacion", rows.isEmpty() ? Collections.emptyMap() : rows.get(0));
        return "postulante/postulacion_detalle";
    }

    @PostMapping("/postulaciones/cancelar/{id}")
    public String cancelarPostulacion(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        Long idPostulante = jdbc.query(
                "SELECT po.id_postulante FROM public.usuario u JOIN public.postulante po ON po.id_usuario = u.id_usuario WHERE lower(u.username)=lower(?) LIMIT 1",
                ps -> ps.setString(1, auth.getName()),
                rs -> rs.next() ? rs.getLong(1) : null
        );
        if (idPostulante == null) { ra.addFlashAttribute("err", "No existe postulante para este usuario."); return "redirect:/postulante/postulaciones"; }
        int rows = jdbc.update("""
                UPDATE public.postulaciones
                   SET estado = 'CANCELADA'
                 WHERE id_postulacion = ? AND id_postulante = ? AND estado = 'REGISTRADA'
        """, id, idPostulante);
        ra.addFlashAttribute("msg", rows > 0 ? "Postulación cancelada." : "No se pudo cancelar la postulación.");
        return "redirect:/postulante/postulaciones";
    }

    /* =================== RECTOR =================== */

    @GetMapping("/rector/aprobaciones")
    public String historialAprobaciones(Model model) {
        String sql = "SELECT * FROM fn_historial_aprobaciones()";
        List<Map<String, Object>> lista = jdbcTemplate.queryForList(sql);
        model.addAttribute("aprobaciones", lista);
        return "rector/aprobaciones_lista";
    }

    /* =================== HELPERS =================== */

    private PublicacionDto mapToDto(Map<String, Object> map) {
        PublicacionDto dto = new PublicacionDto();
        if (map.get("id_hoja") != null) dto.setIdHoja(((Number) map.get("id_hoja")).longValue());
        if (map.get("id_publicacion") != null) dto.setIdPublicacion(((Number) map.get("id_publicacion")).longValue());
        dto.setTitulo((String) map.getOrDefault("titulo", null));
        dto.setCoautores((String) map.getOrDefault("coautores", null));
        dto.setRevistaEditorial((String) map.getOrDefault("revista_editorial", map.getOrDefault("revista", null)));
        dto.setTipoPublicacion((String) map.getOrDefault("tipo_publicacion", null));
        dto.setEditorial((String) map.getOrDefault("editorial", null));
        dto.setIsbn((String) map.getOrDefault("isbn", null));
        dto.setIssn((String) map.getOrDefault("issn", null));
        dto.setDoi((String) map.getOrDefault("doi", null));
        dto.setPaginas((String) map.getOrDefault("paginas", null));
        dto.setVolumen((String) map.getOrDefault("volumen", null));
        dto.setNumero((String) map.getOrDefault("numero", null));
        dto.setUrl((String) map.getOrDefault("url", null));
        dto.setTipoDePublicacion((String) map.getOrDefault("tipo_de_publicacion", map.getOrDefault("descripcion", null)));

        if (map.get("fecha_publicacion") != null) {
            Object fp = map.get("fecha_publicacion");
            if (fp instanceof Date) dto.setFechaPublicacion(((Date) fp).toLocalDate());
            else if (fp instanceof java.sql.Timestamp) dto.setFechaPublicacion(((java.sql.Timestamp)fp).toLocalDateTime().toLocalDate());
        }

        if (map.get("puntaje_obtenido") != null) {
            Object p = map.get("puntaje_obtenido");
            Double punt = (p instanceof Number) ? ((Number) p).doubleValue() : Double.valueOf(p.toString());
            dto.setPuntajeObtenido(punt);
        }

        Object ev = map.get("evaluado");
        Boolean evaluado = Boolean.FALSE;
        if (ev instanceof Boolean) evaluado = (Boolean) ev;
        else if (ev instanceof Number) evaluado = ((Number) ev).intValue() != 0;
        else if (ev != null) evaluado = Boolean.parseBoolean(ev.toString());
        dto.setEvaluado(evaluado);

        if (map.get("evaluado_por") != null) {
            Object ep = map.get("evaluado_por");
            Long evalPor = (ep instanceof Number) ? ((Number) ep).longValue() : Long.valueOf(ep.toString());
            dto.setEvaluadoPor(evalPor);
        }

        Object fe = map.get("fecha_evaluacion");
        if (fe instanceof java.sql.Timestamp) dto.setFechaEvaluacion(((java.sql.Timestamp) fe).toLocalDateTime());
        else if (fe instanceof java.sql.Date) dto.setFechaEvaluacion(((java.sql.Date) fe).toLocalDate().atStartOfDay());
        else if (fe instanceof java.util.Date) dto.setFechaEvaluacion(new java.sql.Timestamp(((java.util.Date)fe).getTime()).toLocalDateTime());

        Object fr = map.get("fecha_registro");
        if (fr instanceof java.sql.Timestamp) dto.setFechaRegistro(((java.sql.Timestamp) fr).toLocalDateTime());
        else if (fr instanceof java.sql.Date) dto.setFechaRegistro(((java.sql.Date) fr).toLocalDate().atStartOfDay());
        else if (fr instanceof java.util.Date) dto.setFechaRegistro(new java.sql.Timestamp(((java.util.Date)fe).getTime()).toLocalDateTime());

        Object a = map.get("activo");
        Boolean activo = Boolean.TRUE;
        if (a instanceof Boolean) activo = (Boolean) a;
        else if (a instanceof Number) activo = ((Number) a).intValue() != 0;
        else if (a != null) activo = Boolean.parseBoolean(a.toString());
        dto.setActivo(activo);

        Object ap = map.get("autor_principal");
        Boolean apBool = Boolean.FALSE;
        if (ap instanceof Boolean) apBool = (Boolean) ap;
        else if (ap instanceof Number) apBool = ((Number) ap).intValue() != 0;
        else if (ap instanceof String) {
            String s = ((String) ap).trim().toLowerCase();
            apBool = s.equals("true") || s.equals("1") || s.equals("on");
        }
        dto.setAutorPrincipal(apBool);

        return dto;
    }
}
