// src/main/java/ec/edu/uteq/contratacion/service/PublicacionService.java
package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.dto.PublicacionDto;
import ec.edu.uteq.contratacion.entity.Publicacion;

public interface PublicacionService {
    Publicacion guardar(PublicacionDto dto);
}
