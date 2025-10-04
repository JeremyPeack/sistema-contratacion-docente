package ec.edu.uteq.contratacion.controller;

import ec.edu.uteq.contratacion.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/debug")
public class DebugAuthController {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public DebugAuthController(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    /** Genera un BCrypt con el mismo encoder que usa tu app */
    @PostMapping("/bcrypt")
    public Map<String, String> bcrypt(@RequestParam String raw) {
        return Map.of("raw", raw, "bcrypt", encoder.encode(raw));
    }

    /** Revisa si el password crudo hace match con lo guardado */
    @PostMapping("/pwd-check")
    public Map<String,Object> check(@RequestParam String username, @RequestParam String raw) {
        var u = repo.findByUsername(username).orElse(null);
        if (u == null) return Map.of("found", false);
        String stored = u.getPassword();
        boolean looksBCrypt = stored != null && (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$") || stored.startsWith("{bcrypt}$2"));
        boolean matches = false;
        try { matches = encoder.matches(raw, stored); } catch (Exception ignored) {}
        return Map.of(
                "found", true,
                "storedSample", stored != null ? stored.substring(0, Math.min(20, stored.length())) + "..." : null,
                "looksBCrypt", looksBCrypt,
                "matches", matches
        );
    }
}
