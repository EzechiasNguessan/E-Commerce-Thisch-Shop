package ci.thischshop.admin;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

@RestController
public class ImageController {
    private final Path folder;

    public ImageController(@Value("${thisch.uploads:./uploads}") String folder) {
        this.folder = Path.of(folder);
    }

    /** L'image est décodée puis réécrite en JPEG : un fichier qui n'en est pas une est refusé. */
    @PostMapping("/api/admin/images")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        BufferedImage source = read(file);
        double scale = Math.min(1.0, 1200.0 / Math.max(source.getWidth(), source.getHeight()));
        BufferedImage output = new BufferedImage(Math.max(1, (int) (source.getWidth() * scale)),
                Math.max(1, (int) (source.getHeight() * scale)), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = output.createGraphics();
        g.drawImage(source.getScaledInstance(output.getWidth(), output.getHeight(), java.awt.Image.SCALE_SMOOTH),
                0, 0, Color.WHITE, null);
        g.dispose();
        Files.createDirectories(folder);
        String name = UUID.randomUUID() + ".jpg";
        ImageIO.write(output, "jpg", folder.resolve(name).toFile());
        return Map.of("url", "/uploads/" + name);
    }

    private BufferedImage read(MultipartFile file) throws IOException {
        try (ImageInputStream input = ImageIO.createImageInputStream(file.getInputStream())) {
            var readers = ImageIO.getImageReaders(input);
            if (readers.hasNext()) {
                ImageReader reader = readers.next();
                try {
                    reader.setInput(input);
                    if ((long) reader.getWidth(0) * reader.getHeight(0) <= 25_000_000L) {
                        return reader.read(0);
                    }
                } finally {
                    reader.dispose();
                }
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Image JPEG ou PNG attendue (25 mégapixels maximum).");
    }
}
