package ec.edu.uteq.contratacion.config;

import ec.edu.uteq.contratacion.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
public class SecurityConfig {

    @Value("${app.cors.allowed-origins:http://localhost:3000}")
    private String allowedOrigins;

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(c -> c.configurationSource(corsSource()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/registro", "/favicon.ico",
                                "/css/**", "/js/**", "/img/**", "/images/**", "/static.img/**",
                                "/webjars/**", "/registro/register", "/debug/**").permitAll()

                        // Auditoría primero (más específico)
                        .requestMatchers("/admin/auditoria/**").hasAnyRole("ADMIN","ADMINISTRADOR")

                        // Revistas (más específico que /admin/**)
                        .requestMatchers("/admin/revistas/**").hasAnyRole("ADMIN","ADMINISTRADOR")

                        // Resto de admin
                        .requestMatchers("/admin/**").hasAnyRole("ADMIN","ADMINISTRADOR")

                        .requestMatchers("/tribunal/**").hasRole("TRIBUNAL")
                        .requestMatchers("/decano/**").hasRole("DECANO")
                        .requestMatchers("/postulante/**").hasRole("POSTULANTE")
                        .requestMatchers("/coordinador/**").hasRole("COORDINADOR")
                        .requestMatchers("/rector/**").hasAnyRole("RECTOR_ADMIN","RECTOR")
                        .requestMatchers("/portal").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login").permitAll()
                        .successHandler(roleSuccessHandler())
                        .failureUrl("/login?error=true")
                )
                .logout(l -> l.logoutUrl("/logout")
                        .logoutSuccessUrl("/login?out")
                        .deleteCookies("JSESSIONID"))
                .authenticationProvider(authenticationProvider());
        return http.build();
    }

    private CorsConfigurationSource corsSource() {
        var cfg = new CorsConfiguration();
        cfg.setAllowedOrigins(List.of(allowedOrigins.split(",")));
        cfg.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        cfg.setAllowedHeaders(List.of("*"));
        cfg.setAllowCredentials(true);
        var src = new UrlBasedCorsConfigurationSource();
        src.registerCorsConfiguration("/**", cfg);
        return src;
    }

    @Bean PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder(); }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        var provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration c) throws Exception {
        return c.getAuthenticationManager();
    }

    @Bean
    public AuthenticationSuccessHandler roleSuccessHandler() {
        return (request, response, authentication) -> {
            Set<String> r = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority).collect(Collectors.toSet());

            boolean admin = r.contains("ROLE_ADMIN") || r.contains("ROLE_ADMINISTRADOR");
            boolean decano = r.contains("ROLE_DECANO");
            boolean tribunal = r.contains("ROLE_TRIBUNAL");
            boolean postulante = r.contains("ROLE_POSTULANTE");
            boolean coordinador = r.contains("ROLE_COORDINADOR");
            boolean rector = r.contains("ROLE_RECTOR_ADMIN") || r.contains("ROLE_RECTOR");

            int count = 0;
            if (admin) count++; if (decano) count++; if (tribunal) count++;
            if (postulante) count++; if (coordinador) count++; if (rector) count++;

            try {
                if (count > 1) { response.sendRedirect("/portal"); return; }
                if (admin) { response.sendRedirect("/admin"); return; }
                if (decano) { response.sendRedirect("/decano"); return; }
                if (tribunal) { response.sendRedirect("/tribunal"); return; }
                if (coordinador) { response.sendRedirect("/coordinador"); return; }
                if (rector) { response.sendRedirect("/rector"); return; }
                if (postulante) { response.sendRedirect("/postulante"); return; }
                response.sendRedirect("/portal");
            } catch (IOException e) { throw new RuntimeException(e); }
        };
    }
}
