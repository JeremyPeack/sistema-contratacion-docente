// src/main/java/ec/edu/uteq/contratacion/controller/DebugForceController.java
package ec.edu.uteq.contratacion.controller;

import ec.edu.uteq.contratacion.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/debug")
public class DebugForceController {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public DebugForceController(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    /** Devuelve info cruda del usuario para ver longitud y posibles espacios */
    @GetMapping("/user")
    public Map<String,Object> info(@RequestParam String username) {
        var u = repo.findByUsername(username).orElse(null);
        if (u == null) return Map.of("found", false);
        String p = u.getPassword();
        return Map.of(
                "found", true,
                "id", u.getId(),                // o getIdUsuario según tu entidad
                "username", u.getUsername(),
                "password_len", p == null ? 0 : p.length(),
                "password_prefix", p == null ? null : p.substring(0, Math.min(12, p.length())),
                "password_suffix", p == null ? null : p.substring(Math.max(0, p.length()-12))
        );
    }

    /** Fuerza la contraseña del usuario usando el MISMO encoder y guarda por JPA */
    @PostMapping("/set-password")
    @Transactional
    public Map<String,Object> setPassword(@RequestParam String username, @RequestParam String raw) {
        var u = repo.findByUsername(username).orElse(null);
        if (u == null) return Map.of("updated", false, "reason", "user not found");
        String hash = encoder.encode(raw);
        u.setPassword(hash);
        // Al estar dentro de @Transactional, el cambio se persiste al salir
        boolean matches = false;
        try { matches = encoder.matches(raw, u.getPassword()); } catch (Exception ignored) {}
        return Map.of(
                "updated", true,
                "matches_now", matches,
                "stored_len", u.getPassword().length(),
                "stored_prefix", u.getPassword().substring(0, 12)
        );
    }

    /** Verifica match con lo guardado (igual que antes, pero seguro de que pega a la fila correcta) */
    @PostMapping("/check")
    public Map<String,Object> check(@RequestParam String username, @RequestParam String raw) {
        var u = repo.findByUsername(username).orElse(null);
        if (u == null) return Map.of("found", false);
        String stored = u.getPassword();
        boolean matches = false;
        try { matches = encoder.matches(raw, stored); } catch (Exception ignored) {}
        return Map.of(
                "found", true,
                "matches", matches,
                "stored_len", stored == null ? 0 : stored.length()
        );
    }
}
