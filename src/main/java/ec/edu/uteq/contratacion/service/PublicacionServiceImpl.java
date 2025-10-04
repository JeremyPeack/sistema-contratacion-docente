package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.dto.PublicacionDto;
import ec.edu.uteq.contratacion.entity.Publicacion;
import ec.edu.uteq.contratacion.repository.PublicacionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class PublicacionServiceImpl implements PublicacionService {

    private final PublicacionRepository publicacionRepository;

    @Value("${app.upload.dir:${user.home}/uploads}")
    private String uploadDir;

    public PublicacionServiceImpl(PublicacionRepository publicacionRepository) {
        this.publicacionRepository = publicacionRepository;
    }

    private Path baseUploadPath() {
        return Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public Publicacion guardar(PublicacionDto dto) {
        // 1) procesar archivo (si existe) — usamos reflexión para ser tolerantes al nombre del getter
        Object archivoObj = invokeGetterIfExists(dto, "getDocumento"); // probamos getDocumento
        if (archivoObj == null) {
            archivoObj = invokeGetterIfExists(dto, "getArchivo");
        }
        if (archivoObj == null) {
            archivoObj = invokeGetterIfExists(dto, "getFile");
        }

        String rutaGuardada = null;
        if (archivoObj instanceof MultipartFile) {
            MultipartFile archivo = (MultipartFile) archivoObj;
            if (archivo != null && !archivo.isEmpty()) {
                // validar PDF (básico)
                String ct = archivo.getContentType();
                String original = archivo.getOriginalFilename() == null ? "archivo.pdf" : archivo.getOriginalFilename();
                if ((ct == null || !"application/pdf".equals(ct)) && !original.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
                    throw new IllegalArgumentException("Solo se permiten archivos PDF");
                }

                try {
                    Path targetDir = baseUploadPath().resolve("publicaciones").resolve("hoja_" + safeGetIdHoja(dto));
                    Files.createDirectories(targetDir);

                    String safeName = System.currentTimeMillis() + "_" + original.replaceAll("[^a-zA-Z0-9\\.\\-_]", "_");
                    Path target = targetDir.resolve(safeName);

                    try (InputStream in = archivo.getInputStream()) {
                        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                    }

                    rutaGuardada = target.toString();

                } catch (IOException e) {
                    throw new RuntimeException("Error guardando archivo de publicación: " + e.getMessage(), e);
                }
            }
        }

        // 2) crear entidad y copiar propiedades por reflexión (solo si existen setters)
        Publicacion entidad = new Publicacion();
        copyPropertiesByReflection(dto, entidad);

        // 3) si hay ruta, intentar setUrl (por reflexión)
        if (rutaGuardada != null) {
            invokeSetterIfExists(entidad, "setUrl", String.class, rutaGuardada);
            // también intentar setDocumentoPath por si tu entidad usa ese nombre
            invokeSetterIfExists(entidad, "setDocumentoPath", String.class, rutaGuardada);
        }

        // 4) fecha de registro si existe setter
        invokeSetterIfExists(entidad, "setFechaRegistro", LocalDateTime.class, LocalDateTime.now());

        // 5) persistir
        return publicacionRepository.save(entidad);
    }

    // --- helpers reflexivos ---

    private Object invokeGetterIfExists(Object obj, String methodName) {
        if (obj == null) return null;
        try {
            Method m = obj.getClass().getMethod(methodName);
            return m.invoke(obj);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException ignored) {
            return null;
        }
    }

    private void invokeSetterIfExists(Object target, String setterName, Class<?> paramType, Object value) {
        if (target == null) return;
        try {
            Method setter = findCompatibleSetter(target.getClass(), setterName, paramType);
            if (setter != null) {
                setter.invoke(target, value);
            }
        } catch (IllegalAccessException | InvocationTargetException ignored) {
            // ignoramos fallos silenciosamente — la copia fue tentativa
        }
    }

    private Method findCompatibleSetter(Class<?> clazz, String setterName, Class<?> paramType) {
        // buscamos setter exactamente, si no, buscamos uno que acepte tipo asignable
        try {
            return clazz.getMethod(setterName, paramType);
        } catch (NoSuchMethodException e) {
            for (Method m : clazz.getMethods()) {
                if (m.getName().equals(setterName) && m.getParameterCount() == 1) {
                    Class<?> p = m.getParameterTypes()[0];
                    if (paramType == null || p.isAssignableFrom(paramType) || paramType.isAssignableFrom(p)) {
                        return m;
                    }
                }
            }
            return null;
        }
    }

    private void copyPropertiesByReflection(Object src, Object target) {
        if (src == null || target == null) return;
        Method[] methods = src.getClass().getMethods();
        for (Method getter : methods) {
            String name = getter.getName();
            if (getter.getParameterCount() != 0) continue;
            if (name.equals("getClass")) continue;
            String prop = null;
            if (name.startsWith("get") && name.length() > 3) {
                prop = name.substring(3);
            } else if (name.startsWith("is") && name.length() > 2) {
                prop = name.substring(2);
            } else {
                continue;
            }
            String setterName = "set" + prop;
            try {
                Object val = getter.invoke(src);
                if (val == null) continue; // opcional: evita sobreescribir con null
                // buscar setter compatible
                Method setter = findCompatibleSetterByName(target.getClass(), setterName, val.getClass());
                if (setter != null) {
                    // intentamos conversión simple: si el setter espera java.sql.Date y val es LocalDate, convertir
                    Object toSet = val;
                    Class<?> expected = setter.getParameterTypes()[0];
                    if (val instanceof java.time.LocalDate && expected.equals(java.sql.Date.class)) {
                        toSet = java.sql.Date.valueOf((java.time.LocalDate) val);
                    } else if (val instanceof java.time.LocalDate && expected.equals(java.util.Date.class)) {
                        toSet = java.util.Date.from(((java.time.LocalDate) val).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
                    }
                    setter.invoke(target, toSet);
                }
            } catch (IllegalAccessException | InvocationTargetException ignored) { }
        }
    }

    private Method findCompatibleSetterByName(Class<?> clazz, String setterName, Class<?> valueClass) {
        try {
            return clazz.getMethod(setterName, valueClass);
        } catch (NoSuchMethodException e) {
            for (Method m : clazz.getMethods()) {
                if (m.getName().equals(setterName) && m.getParameterCount() == 1) {
                    Class<?> p = m.getParameterTypes()[0];
                    if (p.isAssignableFrom(valueClass) || valueClass.isAssignableFrom(p)) {
                        return m;
                    }
                }
            }
            return null;
        }
    }

    private Object safeGetIdHoja(PublicacionDto dto) {
        // intentar getter getIdHoja, getId, getIdPublicacion (varias posibilidades)
        Object v = invokeGetterIfExists(dto, "getIdHoja");
        if (v == null) v = invokeGetterIfExists(dto, "getId");
        if (v == null) v = invokeGetterIfExists(dto, "getIdPublicacion");
        return v == null ? "unknown" : v;
    }
}
