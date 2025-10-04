package ec.edu.uteq.contratacion.config;

import ec.edu.uteq.contratacion.repository.PersonaRepository;
import ec.edu.uteq.contratacion.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@RequiredArgsConstructor
public class PersonaGuard implements HandlerInterceptor {

    private final UsuarioRepository uRepo;
    private final PersonaRepository pRepo;

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        String path = req.getRequestURI();

        // si no es ruta de postulante, no hacer nada
        if (!path.startsWith("/postulante")) return true;

        // permitir acceder al formulario de perfil
        if (path.startsWith("/postulante/perfil")) return true;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return true;

        var usuario = uRepo.findByUsername(auth.getName()).orElse(null);
        if (usuario == null) return true;

        // si no existe persona vinculada a este usuario → redirigir al formulario
        if (!pRepo.existsByUsuarioId(usuario.getId())) {
            res.sendRedirect(req.getContextPath() + "/postulante/perfil");
            return false;
        }

        return true;
    }
}
