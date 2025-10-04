package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.entity.Tribunal;
import ec.edu.uteq.contratacion.entity.TribunalMiembro;
import ec.edu.uteq.contratacion.entity.Usuario;

import java.util.List;

public interface TribunalService {
    Tribunal crearTribunal(Tribunal tribunal, List<Long> idUsuarios, List<String> roles);
    List<Tribunal> listarTribunales();
    List<TribunalMiembro> obtenerTribunalesDelUsuario(Usuario usuario);
}
