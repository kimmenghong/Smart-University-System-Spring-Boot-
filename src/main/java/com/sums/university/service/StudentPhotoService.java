package com.sums.university.service;

import com.sums.university.storage.StorageService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

@Service
public class StudentPhotoService {
    public static final int MAX_FILE_BYTES = 3 * 1024 * 1024;
    private static final long MAX_PIXELS = 12_000_000L;
    private static final int MAX_AXIS = 4096;
    private static final int OUTPUT_AXIS = 900;
    private static final String CATEGORY = "student-portraits-v1";

    private final StorageService storage;

    public StudentPhotoService(StorageService storage) {
        this.storage = storage;
    }

    public boolean hasPhoto(Long studentId) {
        if (studentId == null || studentId <= 0) return false;
        try {
            return Files.isRegularFile(photoPath(studentId), LinkOption.NOFOLLOW_LINKS);
        } catch (RuntimeException ex) {
            return false;
        }
    }

    public boolean selected(MultipartFile file) {
        return file != null && (!file.isEmpty() || (file.getOriginalFilename() != null && !file.getOriginalFilename().isBlank()));
    }

    public Optional<byte[]> readPhoto(Long studentId) {
        if (studentId == null || studentId <= 0) return Optional.empty();
        try {
            Path file = photoPath(studentId);
            if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) return Optional.empty();
            try (var input = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
                byte[] bytes = input.readNBytes(MAX_FILE_BYTES + 1);
                return bytes.length <= MAX_FILE_BYTES && jpeg(bytes) ? Optional.of(bytes) : Optional.empty();
            }
        } catch (IOException | RuntimeException ex) {
            return Optional.empty();
        }
    }

    // Re-encoding drops browser-supplied MIME, filenames, source metadata, extra chunks,
    // and any original bytes. Image dimensions are checked before decoding the raster.
    public byte[] prepare(MultipartFile file) {
        if (file == null || file.getSize() <= 0) throw invalid("Choose a non-empty JPEG or PNG photo.");
        if (file.getSize() > MAX_FILE_BYTES) throw invalid("Choose a photo no larger than 3 MB.");
        try {
            byte[] original;
            try (var data = file.getInputStream()) {
                original = data.readNBytes(MAX_FILE_BYTES + 1);
            }
            if (original.length > MAX_FILE_BYTES) throw invalid("Choose a photo no larger than 3 MB.");
            String format = jpeg(original) ? "JPEG" : png(original) ? "PNG" : null;
            if (format == null) throw invalid("Choose a valid JPEG or PNG photo.");

            try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(original))) {
                var readers = ImageIO.getImageReadersByFormatName(format);
                if (!readers.hasNext()) throw invalid("This image format cannot be opened.");
                var reader = readers.next();
                try {
                    reader.setInput(input, true, true);
                    int width = reader.getWidth(0);
                    int height = reader.getHeight(0);
                    if (width < 1 || height < 1 || width > MAX_AXIS || height > MAX_AXIS || (long) width * height > MAX_PIXELS) {
                        throw invalid("Choose a photo under 4096 × 4096 pixels and 12 megapixels.");
                    }
                    BufferedImage originalImage = reader.read(0);
                    double scale = Math.min(1.0, (double) OUTPUT_AXIS / Math.max(width, height));
                    int targetWidth = Math.max(1, (int) Math.round(width * scale));
                    int targetHeight = Math.max(1, (int) Math.round(height * scale));
                    BufferedImage clean = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = clean.createGraphics();
                    try {
                        g.setColor(Color.WHITE);
                        g.fillRect(0, 0, targetWidth, targetHeight);
                        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                        if (!g.drawImage(originalImage, 0, 0, targetWidth, targetHeight, null)) {
                            throw invalid("Choose a photo that can be opened.");
                        }
                    } finally {
                        g.dispose();
                    }
                    byte[] encoded = encodeJpeg(clean);
                    if (encoded.length > MAX_FILE_BYTES || !jpeg(encoded)) throw invalid("Choose a smaller photo.");
                    return encoded;
                } finally {
                    reader.dispose();
                }
            }
        } catch (InvalidPhotoException ex) {
            throw ex;
        } catch (IOException | RuntimeException ex) {
            throw invalid("The photo could not be opened. Choose a valid JPEG or PNG.");
        }
    }

    public void savePrepared(Long studentId, byte[] jpeg) throws IOException {
        if (jpeg == null || jpeg.length > MAX_FILE_BYTES || !jpeg(jpeg)) {
            throw new IllegalArgumentException("Expected a prepared portrait.");
        }
        Path destination = photoPath(studentId);
        Path staging = Files.createTempFile(destination.getParent(), "portrait-", ".tmp");
        try {
            Files.write(staging, jpeg);
            // Preserve the existing portrait if replacement fails.
            Files.move(staging, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(staging);
        }
    }

    public void remove(Long studentId) throws IOException {
        Files.deleteIfExists(photoPath(studentId));
    }

    private Path photoPath(Long studentId) {
        if (studentId == null || studentId <= 0) throw new IllegalArgumentException("Invalid student ID.");
        return storage.load(studentId + ".jpg", CATEGORY);
    }

    private static byte[] encodeJpeg(BufferedImage image) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        var writers = ImageIO.getImageWritersByFormatName("JPEG");
        if (!writers.hasNext()) throw new IOException("JPEG writer is not available.");
        var writer = writers.next();
        try (var output = new MemoryCacheImageOutputStream(bytes)) {
            writer.setOutput(output);
            writer.write(null, new IIOImage(image, null, null), writer.getDefaultWriteParam());
        } finally {
            writer.dispose();
        }
        return bytes.toByteArray();
    }

    private static boolean jpeg(byte[] bytes) {
        int n = bytes.length;
        return n > 4 && (bytes[0] & 255) == 255 && (bytes[1] & 255) == 216 && (bytes[2] & 255) == 255
                && (bytes[n - 2] & 255) == 255 && (bytes[n - 1] & 255) == 217;
    }

    private static boolean png(byte[] bytes) {
        byte[] magic = {(byte) 137, 80, 78, 71, 13, 10, 26, 10};
        byte[] ending = {0, 0, 0, 0, 73, 69, 78, 68, (byte) 174, 66, 96, (byte) 130};
        if (bytes.length < 45) return false;
        for (int i = 0; i < magic.length; i++) if (bytes[i] != magic[i]) return false;
        for (int i = 0; i < ending.length; i++) if (bytes[bytes.length - ending.length + i] != ending[i]) return false;
        return true;
    }

    private static InvalidPhotoException invalid(String message) {
        return new InvalidPhotoException(message);
    }

    public static final class InvalidPhotoException extends IllegalArgumentException {
        private InvalidPhotoException(String message) { super(message); }
    }
}
