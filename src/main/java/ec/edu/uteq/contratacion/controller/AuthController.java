package ec.edu.uteq.contratacion.controller;

import ec.edu.uteq.contratacion.dto.RegisterRequest;
import ec.edu.uteq.contratacion.entity.Usuario;
import ec.edu.uteq.contratacion.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/registro")
public class AuthController {

    private final AuthService authService;
    private final JdbcTemplate jdbc;

    public AuthController(AuthService s, JdbcTemplate jdbc) {
        this.authService = s;
        this.jdbc = jdbc;
    }

    // 🔹 Registro general (Administrador o sistema)
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        try {
            Usuario u = authService.register(req);

            if (u.isPrimerIngreso()) {
                return ResponseEntity.ok(Map.of(
                        "id", u.getId(),
                        "username", u.getUsername(),
                        "email", u.getEmail(),
                        "primerIngreso", true,
                        "message", "Usuario creado. Requiere cambiar contraseña."
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "id", u.getId(),
                    "username", u.getUsername(),
                    "email", u.getEmail(),
                    "primerIngreso", false,
                    "message", "Usuario creado con éxito."
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // 🔹 Registro exclusivo de postulantes
    @PostMapping("/postulante")
    public ResponseEntity<?> registrarPostulante(@Valid @RequestBody RegisterRequest req) {
        try {
            // 🔸 Reutilizar el método register de AuthService
            Usuario u = authService.register(req); // Esto ya asigna rol POSTULANTE, genera user/clave, envía correo

            return ResponseEntity.ok(Map.of(
                    "username", u.getUsername(),
                    "email", u.getEmail(),
                    "message", "✅ Registro exitoso. Revisa tu correo para confirmar tu cuenta."
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "❌ Error al registrar: " + e.getMessage()));
        }
    }

    // 🔹 Verificar token desde el enlace del correo
    @GetMapping("/auth/verificar")
    public String verificarToken(@RequestParam String token, RedirectAttributes ra) {
        try {
            Map<String, Object> datos = jdbc.queryForMap("SELECT * FROM auth_verification_token WHERE token = ?", token);

            if (datos.get("confirmed_at") != null) {
                ra.addFlashAttribute("msg", "Este token ya fue usado.");
                return "redirect:/login";
            }

            LocalDateTime expira = ((Timestamp) datos.get("expires_at")).toLocalDateTime();
            if (expira.isBefore(LocalDateTime.now())) {
                ra.addFlashAttribute("err", "El token ha expirado.");
                return "redirect:/login";
            }

            jdbc.update("UPDATE auth_verification_token SET confirmed_at = now() WHERE token = ?", token);
            ra.addFlashAttribute("msg", "Correo verificado correctamente. Ya puedes iniciar sesión.");
            return "redirect:/login";

        } catch (Exception e) {
            ra.addFlashAttribute("err", "Token inválido.");
            return "redirect:/login";
        }
    }

    // 🔹 Verificación alternativa
    @GetMapping("/auth/verificar/correo")
    public String verificarCorreo(@RequestParam String token, RedirectAttributes ra) {
        try {
            String sql = """
                SELECT email FROM auth_verification_token
                WHERE token = ? AND expires_at > CURRENT_TIMESTAMP AND confirmed_at IS NULL
            """;

            List<String> resultado = jdbc.query(sql, (rs, rowNum) -> rs.getString("email"), token);

            if (resultado.isEmpty()) {
                ra.addFlashAttribute("err", "❌ Token inválido, expirado o ya usado.");
                return "redirect:/login";
            }

            String email = resultado.get(0);

            jdbc.update("UPDATE auth_verification_token SET confirmed_at = CURRENT_TIMESTAMP WHERE token = ?", token);
            jdbc.update("UPDATE usuario SET estado = 'ACTIVO' WHERE email = ?", email);

            ra.addFlashAttribute("msg", "✅ Correo verificado exitosamente. Ya puedes iniciar sesión.");
            return "redirect:/login";

        } catch (Exception e) {
            ra.addFlashAttribute("err", "❌ Error al verificar correo: " + e.getMessage());
            return "redirect:/login";
        }
    }
}
