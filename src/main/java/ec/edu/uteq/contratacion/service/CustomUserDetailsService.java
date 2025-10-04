package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UsuarioRepository repo;
    public CustomUserDetailsService(UsuarioRepository repo){ this.repo = repo; }
    @Override
    public UserDetails loadUserByUsername(String userOrEmail) throws UsernameNotFoundException {
        var u = repo.findByUsernameIgnoreCaseOrEmailIgnoreCase(userOrEmail, userOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        var authorities = u.getRoles().stream()
                .map(r -> "ROLE_" + r.getNombre())
                .map(org.springframework.security.core.authority.SimpleGrantedAuthority::new)
                .toList();
        return new org.springframework.security.core.userdetails.User(u.getUsername(), u.getPassword(), authorities);
    }


}

