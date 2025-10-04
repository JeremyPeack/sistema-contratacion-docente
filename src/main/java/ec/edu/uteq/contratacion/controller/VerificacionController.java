package ec.edu.uteq.contratacion.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;

@Controller
public class VerificacionController {

    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;

    public VerificacionController(JdbcTemplate jdbc, PasswordEncoder encoder) {
        this.jdbc = jdbc;
        this.encoder = encoder;
    }

    // ✅ Verificar el token de correo
    @GetMapping("/auth/verificar")
    public String verificarToken(@RequestParam String token, Model model) {
        try {
            Map<String, Object> datos = jdbc.queryForMap(
                    "SELECT * FROM auth_verification_token WHERE token = ?", token
            );

            // ❌ Ya confirmado
            if (datos.get("confirmed_at") != null) {
                model.addAttribute("error", "❌ Este token ya fue usado.");
                return "auth/resultado_verificacion";
            }

            // ❌ Token expirado
            LocalDateTime expira = ((Timestamp) datos.get("expires_at")).toLocalDateTime();
            if (expira.isBefore(LocalDateTime.now())) {
                model.addAttribute("error", "❌ El token ha expirado.");
                return "auth/resultado_verificacion";
            }

            // ✅ Token válido → marcar como confirmado
            jdbc.update("UPDATE auth_verification_token SET confirmed_at = now() WHERE token = ?", token);

            // Obtener usuario por correo
            String email = (String) datos.get("email");
            Map<String, Object> user = jdbc.queryForMap("SELECT username FROM usuario WHERE email = ?", email);
            String username = (String) user.get("username");

            // Mostrar vista de cambio de contraseña
            model.addAttribute("username", username);
            return "auth/cambiar_contrasena";

        } catch (Exception e) {
            model.addAttribute("error", "❌ Token inválido o inexistente.");
            return "auth/resultado_verificacion";
        }
    }

    // ✅ Cambiar la contraseña después de verificación
    @PostMapping("/auth/cambiar")
    public String cambiarPassword(
            @RequestParam String username,
            @RequestParam String password1,
            @RequestParam String password2,
            RedirectAttributes ra
    ) {
        if (!password1.equals(password2)) {
            ra.addFlashAttribute("err", "⚠️ Las contraseñas no coinciden.");
            ra.addFlashAttribute("username", username);
            return "redirect:/auth/cambiar-contraseña";
        }

        // 🔒 Guardar nueva contraseña cifrada y marcar como primer_ingreso = false
        String nueva = encoder.encode(password1);
        jdbc.update("UPDATE usuario SET password = ?, primer_ingreso = false WHERE username = ?", nueva, username);

        ra.addFlashAttribute("msg", "✅ Contraseña actualizada correctamente. Ya puedes iniciar sesión.");
        return "redirect:/login";
    }
}
