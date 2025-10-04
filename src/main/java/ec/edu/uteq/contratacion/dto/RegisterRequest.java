package ec.edu.uteq.contratacion.dto;

import jakarta.validation.constraints.*;

public class RegisterRequest {
    @NotBlank @Size(min = 3, max = 50)  private String username;
    @NotBlank @Email @Size(max = 100) private String email;
    @NotBlank @Size(min = 6, max = 100)  private String password;
    private String rol; // opcional. Si viene vacío -> "POSTULANTE"

    // Getters y Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
