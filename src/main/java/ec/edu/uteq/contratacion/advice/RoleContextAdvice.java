package ec.edu.uteq.contratacion.advice;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Set;
import java.util.stream.Collectors;

@ControllerAdvice
public class RoleContextAdvice {

    @ModelAttribute("ctxRole")
    public String ctxRole(Authentication auth){
        if (auth==null) return "";
        Set<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).collect(Collectors.toSet());

        if (roles.contains("ROLE_DECANO")) return "DECANO";
        if (roles.contains("ROLE_TRIBUNAL")) return "TRIBUNAL";
        if (roles.contains("ROLE_POSTULANTE")) return "POSTULANTE";
        if (roles.contains("ROLE_ADMIN") || roles.contains("ROLE_ADMINISTRADOR")) return "ADMIN";
        return "";
    }
}
