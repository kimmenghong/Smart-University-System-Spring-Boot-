package com.sums.university.storage;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.Locale;

/** Bounded signature checks; files remain private downloads, never executable web content. */
public final class UploadContentValidator {
    private UploadContentValidator() {}

    public static void validate(MultipartFile file, String extension) {
        try (var input = file.getInputStream()) {
            byte[] header = input.readNBytes(8192);
            String ext = extension.toLowerCase(Locale.ROOT);
            boolean valid = switch (ext) {
                case "pdf" -> startsWith(header, new byte[]{'%', 'P', 'D', 'F', '-'});
                case "png" -> startsWith(header, new byte[]{(byte)137, 80, 78, 71, 13, 10, 26, 10});
                case "jpg", "jpeg" -> startsWith(header, new byte[]{(byte)255, (byte)216, (byte)255});
                case "zip", "docx", "pptx", "xlsx" -> startsWith(header, new byte[]{80, 75, 3, 4})
                        || (ext.equals("zip") && startsWith(header, new byte[]{80, 75, 5, 6}));
                case "doc", "ppt", "xls" -> startsWith(header, new byte[]{(byte)208, (byte)207, 17, (byte)224, (byte)161, (byte)177, 26, (byte)225});
                case "txt", "java", "sql", "csv" -> isText(header);
                default -> false;
            };
            if (!valid) throw new IllegalArgumentException("File content does not match the permitted file type.");
        } catch (IOException ex) {
            throw new IllegalArgumentException("Unable to validate uploaded file.", ex);
        }
    }

    private static boolean startsWith(byte[] data, byte[] signature) {
        if (data.length < signature.length) return false;
        for (int i = 0; i < signature.length; i++) if (data[i] != signature[i]) return false;
        return true;
    }

    private static boolean isText(byte[] data) {
        if (startsWith(data, new byte[]{'M', 'Z'}) || startsWith(data, new byte[]{127, 'E', 'L', 'F'})) return false;
        for (byte b : data) if (b == 0) return false;
        try {
            var decoder = java.nio.charset.StandardCharsets.UTF_8.newDecoder();
            var result = decoder.decode(java.nio.ByteBuffer.wrap(data), java.nio.CharBuffer.allocate(data.length), data.length < 8192);
            if (result.isError()) result.throwException();
            return true;
        } catch (java.nio.charset.CharacterCodingException ex) {
            return false;
        }
    }
}
