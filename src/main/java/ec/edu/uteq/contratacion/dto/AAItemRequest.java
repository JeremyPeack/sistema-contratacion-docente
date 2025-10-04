// src/main/java/ec/edu/uteq/contratacion/dto/AAItemRequest.java
package ec.edu.uteq.contratacion.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Data
public class AAItemRequest {
    private Long idPostulante;     // obligatorio
    private String codigo;         // CONADIS, DISCAP, etc.
    private String valor;          // "30" si requiere_valor
    private String numeroCertificado;
    private String observaciones;
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private LocalDate fechaObtencion;
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private LocalDate fechaVencimiento;
}
