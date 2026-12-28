package com.explorelanka.backend.service;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;
@Service
public class ImageService {
    private final Path directory;
    public ImageService(@Value("${app.upload-dir}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }
    public String upload(MultipartFile file) throws IOException {
        if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024)
            throw new IllegalArgumentException("Choose an image smaller than 5 MB");
        // Inspect dimensions before decoding to avoid decompression bombs. Re-encode to
        // discard metadata and active content.
        try (var input = ImageIO.createImageInputStream(file.getInputStream())) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext())
                throw new IllegalArgumentException("Choose a JPEG or PNG image");
            var reader = readers.next();
            try {
                reader.setInput(input);
                String format = reader.getFormatName();
                if (!format.equalsIgnoreCase("JPEG") && !format.equalsIgnoreCase("PNG"))
                    throw new IllegalArgumentException("Choose a JPEG or PNG image");
                if ((long) reader.getWidth(0) * reader.getHeight(0) > 20000000)
                    throw new IllegalArgumentException("Image dimensions are too large");
                var image = reader.read(0);
                Files.createDirectories(directory);
                String name = UUID.randomUUID() + ".png";
                ImageIO.write(image, "png", directory.resolve(name).toFile());
                return "/uploads/" + name;
            } finally {
                reader.dispose();
            }
        }
    }
}
