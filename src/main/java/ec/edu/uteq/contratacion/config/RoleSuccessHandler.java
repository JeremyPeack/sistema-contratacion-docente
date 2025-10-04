// src/main/java/ec/edu/uteq/contratacion/config/RoleSuccessHandler.java
package ec.edu.uteq.contratacion.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

public class RoleSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        Set<String> roles = authentication.getAuthorities()
                .stream().map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        // Ajusta estos nombres a lo que tienes en la tabla "roles.nombre"
        if (roles.contains("ROLE_ADMIN") || roles.contains("ROLE_ADMINISTRADOR")) {
            response.sendRedirect("/admin");
        } else if (roles.contains("ROLE_DECANO")) {
            response.sendRedirect("/decano");
        } else if (roles.contains("ROLE_COORDINADOR")) {
            response.sendRedirect("/coordinador");
        } else if (roles.contains("ROLE_RECTOR") || roles.contains("ROLE_RECTOR_ADMIN")) {
            response.sendRedirect("/rector");
        } else if (roles.contains("ROLE_TRIBUNAL")) {
            response.sendRedirect("/tribunal");
        } else {
            // por defecto postulante
            response.sendRedirect("/dashboard");
        }
    }
}
