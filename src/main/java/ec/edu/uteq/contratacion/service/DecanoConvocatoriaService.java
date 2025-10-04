package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.entity.Convocatoria;
import ec.edu.uteq.contratacion.repository.ConvocatoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DecanoConvocatoriaService {
    private final ConvocatoriaRepository repo;

    public DecanoConvocatoriaService(ConvocatoriaRepository repo){ this.repo = repo; }

    @Transactional
    public Long clonar(Long id){
        var src = repo.findById(id).orElseThrow();
        var c = new Convocatoria();
        // Copia campos conocidos. Ajusta nombres si difieren en tu entidad:
        c.setNumero_convocatoria((src.getNumero_convocatoria()==null? "": src.getNumero_convocatoria()) + "-C");
        c.setTitulo(src.getTitulo());
        c.setDescripcion(src.getDescripcion());
        c.setFacultad(src.getFacultad());
        c.setDepartamento(src.getDepartamento());
        c.setTipo_dedicacion(src.getTipo_dedicacion());
        c.setFecha_apertura(src.getFecha_apertura());
        c.setFecha_cierre(src.getFecha_cierre());
        c.setEstado("BORRADOR");
        return repo.save(c).getIdConvocatoria();
    }

    @Transactional
    public void enviar(Long id){
        var c = repo.findById(id).orElseThrow();
        if (!"BORRADOR".equalsIgnoreCase(nvl(c.getEstado(),"BORRADOR")))
            return; // no-op si no es borrador
        repo.cambiarEstado(id, "ENVIADA");
    }

    @Transactional
    public void retirar(Long id){
        var c = repo.findById(id).orElseThrow();
        if (!"ENVIADA".equalsIgnoreCase(nvl(c.getEstado(),"")))
            return;
        repo.cambiarEstado(id, "BORRADOR");
    }

    private static String nvl(String s, String d){ return s==null?d:s; }
}
