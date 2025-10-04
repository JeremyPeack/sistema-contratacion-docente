package ec.edu.uteq.contratacion.dto;

import lombok.Data;

@Data
public class TribunalMemberDto {
    private Long idUsuario;
    private String rolTribunal;    // e.g. PRESIDENTE, VOCAL_1, VOCAL_2, SECRETARIO, SUPLENTE
    private Boolean activo = true;
}
