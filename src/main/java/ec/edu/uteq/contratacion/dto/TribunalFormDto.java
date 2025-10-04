package ec.edu.uteq.contratacion.dto;

import lombok.Data;
import java.util.List;

@Data
public class TribunalFormDto {
    private Long idTribunal; // null para nuevo
    private String nombre;
    private Long idConvocatoria;
    private String resolucion;
    private String observaciones;
    private List<TribunalMemberDto> miembros;
}
