package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.entity.AccionesAfirmativas;
import ec.edu.uteq.contratacion.repository.AccionesAfirmativasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Optional;

@Service
public class AccionAfirmativaService {

    private final AccionesAfirmativasRepository repo;
    private final Path uploadBase = Paths.get("uploads/acciones_afirmativas");

    public AccionAfirmativaService(AccionesAfirmativasRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public AccionesAfirmativas save(Long idPostulante,
                                    AccionesAfirmativas in,
                                    MultipartFile certificadoConadis,
                                    MultipartFile certificadoMovilidad) throws IOException {

        if (idPostulante == null) throw new IllegalArgumentException("idPostulante requerido");
        Files.createDirectories(uploadBase);

        // upsert por postulante: toma la última o crea nueva
        AccionesAfirmativas aa = repo.findLastByIdPostulante(idPostulante)
                .orElseGet(AccionesAfirmativas::new);

        // siempre setear el postulante
        aa.setIdPostulante(idPostulante);

        // mapear flags de forma segura (checkbox no enviado => false)
        aa.setPersonaDiscapacitada(Boolean.TRUE.equals(in.getPersonaDiscapacitada()));
        aa.setPorcentajeDiscapacidad(in.getPorcentajeDiscapacidad());     // puede ser null
        aa.setMadreCabeceraFamilia(Boolean.TRUE.equals(in.getMadreCabeceraFamilia()));
        aa.setResidenteZonaRural(Boolean.TRUE.equals(in.getResidenteZonaRural()));
        aa.setEcuatorianoExterior(Boolean.TRUE.equals(in.getEcuatorianoExterior()));
        aa.setGenero(in.getGenero());                                      // puede ser null o ""

        // manejar archivos; si no hay nuevo, conserva el existente
        if (certificadoConadis != null && !certificadoConadis.isEmpty()) {
            aa.setCertificadoConadis(guardarPdf(certificadoConadis, idPostulante, "conadis"));
        }
        if (certificadoMovilidad != null && !certificadoMovilidad.isEmpty()) {
            aa.setCertificadoMovilidadHumana(guardarPdf(certificadoMovilidad, idPostulante, "movilidad"));
        }

        return repo.save(aa);
    }

    private String guardarPdf(MultipartFile f, Long idPostulante, String pref) throws IOException {
        String original = Optional.ofNullable(f.getOriginalFilename()).orElse("doc.pdf").toLowerCase();
        if (!"application/pdf".equals(f.getContentType()) && !original.endsWith(".pdf"))
            throw new IOException("Solo PDF");
        if (f.getSize() > 10 * 1024 * 1024)
            throw new IOException("PDF > 10MB");

        Path dir = uploadBase.resolve("postulante_" + idPostulante);
        Files.createDirectories(dir);
        String fn = pref + "_" + System.currentTimeMillis() + ".pdf";
        Path target = dir.resolve(fn);
        Files.copy(f.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return target.toString();
    }
}
