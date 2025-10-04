package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.dto.RegisterRequest;
import ec.edu.uteq.contratacion.entity.Rol;
import ec.edu.uteq.contratacion.entity.Usuario;
import ec.edu.uteq.contratacion.repository.RolRepository;
import ec.edu.uteq.contratacion.repository.UsuarioRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.*;
import java.time.LocalDateTime;      // <-- Agrega esto
import java.sql.Timestamp;           // <-- Y esto
import java.util.UUID;
import java.time.LocalDateTime;
import java.sql.Timestamp;
import java.util.UUID;



@Service
public class AuthService {

    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;
    private final PasswordEncoder encoder;
    private final JdbcTemplate jdbc;
    private final JavaMailSender mailSender;




    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";

    public AuthService(UsuarioRepository usuarioRepo,
                       RolRepository rolRepo,
                       PasswordEncoder encoder,
                       JdbcTemplate jdbc,
                       JavaMailSender mailSender) {
        this.usuarioRepo = usuarioRepo;
        this.rolRepo = rolRepo;
        this.encoder = encoder;
        this.jdbc = jdbc;
        this.mailSender = mailSender;


    }

    // =================== UTILIDADES ===================

    private String slug(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        n = n.replaceAll("\\p{M}+", "");
        n = n.replaceAll("[^a-z0-9]+", "");
        return n;
    }

    private String deriveDbUsername(String username, String nombres, String apellidos) {
        if (nombres != null && !nombres.isBlank() && apellidos != null && !apellidos.isBlank()) {
            String n = slug(nombres);
            String[] aps = apellidos.trim().split("\\s+");
            String apFinal = aps.length == 0 ? "" : slug(aps[aps.length - 1]);
            String inicial = n.isBlank() ? "" : n.substring(0, 1);
            return (inicial + apFinal);
        }
        if (username != null && !username.isBlank()) {
            String u = username.trim();
            String[] parts = u.split("[\\s._-]+");
            if (parts.length >= 2) {
                String inicial = slug(parts[0]);
                String ap = slug(parts[parts.length - 1]);
                if (!inicial.isBlank()) inicial = inicial.substring(0, 1);
                return inicial + ap;
            }
            return slug(u);
        }
        return "user";
    }

    private String uniqueDbUsername(String base) {
        String candidate = base;
        int i = 1;
        while (usuarioRepo.existsByPostgresUsernameIgnoreCase(candidate)) {
            candidate = base + i;
            i++;
        }
        return candidate;
    }

    private String dbRoleFromAppRole(String rolApp) {
        switch (rolApp.toUpperCase(Locale.ROOT)) {
            case "ADMIN":         return "admin_user";
            case "RECTOR_ADMIN":  return "rector_admin_user";
            case "DECANO":        return "decano_user";
            case "COORDINADOR":   return "coordinador_user";
            case "TRIBUNAL":      return "tribunal_user";
            case "POSTULANTE":
            default:              return "postulante_user";
        }
    }

    private void upsertDbUser(String dbUsername, String dbPassword, String dbRole) {
        try {
            jdbc.update("CALL security.create_db_user(?, ?, ?)", dbUsername, dbPassword, dbRole);
        } catch (DataAccessException ex) {
            throw new RuntimeException("Error creando usuario de BD: " + ex.getMessage(), ex);
        }
    }

    private String generarClaveSegura(int length) {
        SecureRandom r = new SecureRandom();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(r.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    private void enviarCorreoCredenciales(String to, String username, String tempPwd) {
        String token = UUID.randomUUID().toString();
        LocalDateTime expira = LocalDateTime.now().plusHours(24);

        jdbc.update("INSERT INTO auth_verification_token (token, email, expires_at) VALUES (?, ?, ?)",
                token, to, Timestamp.valueOf(expira));

        String url = "http://localhost:8080/auth/verificar?token=" + token;

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom("contrataciondocentereact@gmail.com");
        msg.setTo(to);
        msg.setSubject("SCD-UTEQ: Verifica tu cuenta");

        msg.setText("""
        Estimado usuario,

        Se ha creado tu cuenta en el sistema de Contratación Docente SCD-UTEQ.

        Usuario: %s
        Contraseña temporal: %s

        Verifica tu correo haciendo clic en el siguiente enlace:
        %s

        Atentamente,
        SCD-UTEQ
        """.formatted(username, tempPwd, url));

        mailSender.send(msg);
    }

    // =================== SERVICIOS PÚBLICOS ===================

    @Transactional
    public Usuario register(RegisterRequest req) {
        if (usuarioRepo.existsByUsernameIgnoreCase(req.getUsername()))
            throw new RuntimeException("El username ya existe");
        if (usuarioRepo.existsByEmailIgnoreCase(req.getEmail()))
            throw new RuntimeException("El email ya existe");

        Usuario u = new Usuario();
        u.setUsername(req.getUsername());
        u.setEmail(req.getEmail());
        u.setPassword(encoder.encode(req.getPassword()));

        String rolNombre = (req.getRol() == null || req.getRol().isBlank()) ? "POSTULANTE" : req.getRol().trim();
        Rol rol = rolRepo.findByNombre(rolNombre)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + rolNombre));
        u.setRoles(Set.of(rol));

        String base = deriveDbUsername(req.getUsername(), null, null);
        String dbUser = uniqueDbUsername(base);
        String dbPass = req.getPassword();
        String dbRole = dbRoleFromAppRole(rolNombre);

        u.setPostgresUsername(dbUser);
        u.setPostgresPassword(dbPass);

        Usuario guardado = usuarioRepo.save(u);
        upsertDbUser(dbUser, dbPass, dbRole);
        enviarCorreoCredenciales(req.getEmail(), req.getUsername(), req.getPassword());
        return guardado;
    }

    public List<Usuario> adminListUsers() {
        return usuarioRepo.findAll();
    }

    public void eliminarUsuario(Long id) {
        usuarioRepo.deleteById(id);
    }

    @Transactional
    public Usuario adminCreateUserAuto(String username,
                                       String email,
                                       String rawPassword,
                                       String rolAplicativo,
                                       String nombres,
                                       String apellidos) {
        Optional<Usuario> existente = usuarioRepo.findByUsernameIgnoreCase(username);
        if (existente.isPresent()) {
            agregarRolSiNoTiene(username, rolAplicativo);
            String dbRole = dbRoleFromAppRole(rolAplicativo);
            upsertDbUser(existente.get().getPostgresUsername(), rawPassword, dbRole);
            return existente.get();
        }

        if (usuarioRepo.existsByEmailIgnoreCase(email))
            throw new RuntimeException("El email ya existe");

        Usuario u = new Usuario();
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(encoder.encode(rawPassword));

        Rol rol = rolRepo.findByNombre(rolAplicativo)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + rolAplicativo));
        u.setRoles(Set.of(rol));

        String base = deriveDbUsername(username, nombres, apellidos);
        String dbUser = uniqueDbUsername(base);
        String dbPass = rawPassword;
        String dbRole = dbRoleFromAppRole(rolAplicativo);

        u.setPostgresUsername(dbUser);
        u.setPostgresPassword(dbPass);

        Usuario guardado = usuarioRepo.save(u);
        upsertDbUser(dbUser, dbPass, dbRole);

        return guardado;
    }

    @Transactional
    public void agregarRolSiNoTiene(String username, String rolAplicativo) {
        Usuario u = usuarioRepo.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + username));

        Rol rol = rolRepo.findByNombre(rolAplicativo)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + rolAplicativo));

        if (u.getRoles().stream().noneMatch(r -> r.getNombre().equalsIgnoreCase(rolAplicativo))) {
            u.getRoles().add(rol);
            usuarioRepo.save(u);
            String dbRole = dbRoleFromAppRole(rolAplicativo);
            upsertDbUser(u.getPostgresUsername(), u.getPostgresPassword(), dbRole);
        }
    }

    @Transactional
    public Usuario adminCrearConClaveYCorreo(String username,
                                             String email,
                                             String rolAplicativo,
                                             String nombres,
                                             String apellidos) {

        if (usuarioRepo.existsByUsernameIgnoreCase(username))
            throw new RuntimeException("El username ya existe");

        if (usuarioRepo.existsByEmailIgnoreCase(email))
            throw new RuntimeException("El email ya existe");

        String tempPwd = generarClaveSegura(12);

        Usuario u = new Usuario();
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(encoder.encode(tempPwd));
        u.setNombres(nombres);
        u.setApellidos(apellidos);
        u.setEstado("ACTIVO");

        Rol rol = rolRepo.findByNombre(rolAplicativo)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + rolAplicativo));
        u.setRoles(Set.of(rol));

        String base = deriveDbUsername(username, nombres, apellidos);
        String dbUser = uniqueDbUsername(base);
        String dbRole = dbRoleFromAppRole(rolAplicativo);

        u.setPostgresUsername(dbUser);
        u.setPostgresPassword(tempPwd); // contraseña sin encriptar para PostgreSQL

        Usuario guardado = usuarioRepo.save(u);
        System.out.println("✅ Usuario guardado en BD: " + guardado.getUsername());

        try {
            upsertDbUser(dbUser, tempPwd, dbRole);
            System.out.println("✅ Usuario creado en PostgreSQL");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("❌ Error al crear usuario en PostgreSQL: " + e.getMessage());
        }

        try {
            enviarCorreoCredenciales(email, username, tempPwd);
            System.out.println("✅ Correo enviado a " + email);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("❌ Error al enviar correo: " + e.getMessage());
        }
        String token = UUID.randomUUID().toString();
        LocalDateTime expira = LocalDateTime.now().plusHours(24);

        jdbc.update("INSERT INTO auth_verification_token (token, email, expires_at) VALUES (?, ?, ?)",
                token, email, Timestamp.valueOf(expira));



        return guardado;
    }

}
