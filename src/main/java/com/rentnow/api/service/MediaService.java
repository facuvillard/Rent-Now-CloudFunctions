package com.rentnow.api.service;

import com.rentnow.api.config.AppProperties;
import com.rentnow.api.error.ApiException;
import com.rentnow.api.model.MediaFile;
import com.rentnow.api.repository.MediaFileRepository;
import com.rentnow.api.security.AuthUser;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.UUID;

/** Almacenamiento en disco local. Para pasar a S3 se reemplaza esta clase. */
@Service
public class MediaService {
    public record Stored(Resource resource, String contentType) {}

    private final MediaFileRepository files;
    private final Path dir;
    private final String publicUrl;

    MediaService(MediaFileRepository files, AppProperties props) {
        this.files = files;
        this.dir = Path.of(props.mediaDir()).toAbsolutePath();
        this.publicUrl = props.publicUrl();
    }

    public String store(MultipartFile file, AuthUser user) {
        try {
            byte[] bytes = file.getBytes();
            String type = detect(bytes);
            String name = UUID.randomUUID() + "." + type.substring("image/".length());
            Files.createDirectories(dir);
            Files.write(dir.resolve(name), bytes);
            MediaFile entity = new MediaFile();
            entity.name = name;
            entity.ownerId = user.id();
            entity.contentType = type;
            files.save(entity);
            return publicUrl + "/api/media/" + name;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Se decide por el contenido, no por el nombre ni el tipo que declara el cliente. */
    private static String detect(byte[] b) {
        if (b.length > 3 && b[0] == (byte) 0xFF && b[1] == (byte) 0xD8 && b[2] == (byte) 0xFF) return "image/jpeg";
        if (b.length > 8 && b[0] == (byte) 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') return "image/png";
        if (b.length > 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return "image/webp";
        throw ApiException.badRequest("Solo se admiten imágenes JPEG, PNG o WebP");
    }

    private MediaFile find(String name) { return files.findById(name).orElseThrow(() -> ApiException.notFound("El archivo")); }

    public Stored load(String name) {
        MediaFile file = find(name); // solo nombres registrados: no hay recorrido de rutas
        Resource resource = new FileSystemResource(dir.resolve(file.name));
        if (!resource.exists()) throw ApiException.notFound("El archivo");
        return new Stored(resource, file.contentType);
    }

    public void delete(String name, AuthUser user) {
        MediaFile file = find(name);
        if (!user.isAdmin() && !user.id().equals(file.ownerId)) throw ApiException.forbidden();
        files.delete(file);
        try {
            Files.deleteIfExists(dir.resolve(file.name));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
