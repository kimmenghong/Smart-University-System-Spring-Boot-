package com.sums.university.storage;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import static org.assertj.core.api.Assertions.*;

class UploadContentValidatorTest {
    @Test
    void browserPdfContentTypeCannotDisguiseExecutable() {
        var file = new MockMultipartFile("file", "report.pdf", "application/pdf", "MZ executable".getBytes());
        assertThatThrownBy(() -> UploadContentValidator.validate(file, "pdf")).isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    void validSignatureDoesNotDependOnBrowserContentType() {
        var file = new MockMultipartFile("file", "report.pdf", "text/html", "%PDF-1.7\nTest".getBytes());
        assertThatCode(() -> UploadContentValidator.validate(file, "pdf")).doesNotThrowAnyException();
    }
    @Test
    void binaryTextAndFakeOfficeFilesAreRejected() {
        assertThatThrownBy(() -> UploadContentValidator.validate(new MockMultipartFile("file", new byte[]{1, 0, 3}), "txt"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> UploadContentValidator.validate(new MockMultipartFile("file", "not an office archive".getBytes()), "docx"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
