package com.bahrdar_university.incident_reporting_system.business.service.impl;

import com.bahrdar_university.incident_reporting_system.business.exception.ApiException;
import com.bahrdar_university.incident_reporting_system.business.model.StoredImage;
import com.bahrdar_university.incident_reporting_system.business.model.ValidatedImage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImageStorageServiceTest {

    @TempDir
    Path tempDir;

    private static byte[] sampleImageBytes(String format) throws IOException {
        BufferedImage img = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, format, out);
        return out.toByteArray();
    }

    @Test
    void validatesStoresAndLoadsRealPngImage() throws IOException {
        ImageStorageService service = new ImageStorageService(tempDir.toString());
        byte[] png = sampleImageBytes("png");
        MockMultipartFile file = new MockMultipartFile("images", "../photo.png", "image/png", png);

        List<ValidatedImage> validated = service.validate(List.of(file));
        assertThat(validated).hasSize(1);
        assertThat(validated.get(0).originalName()).isEqualTo("photo.png");

        StoredImage stored = service.store(validated.get(0));
        assertThat(stored.storedFileName()).endsWith(".png");
        assertThat(Files.exists(tempDir.resolve(stored.storedFileName()))).isTrue();
        assertThat(service.load(stored.storedFileName()).exists()).isTrue();
    }

    @Test
    void rejectsSpoofedMimeTypeAndTooManyFiles() throws IOException {
        ImageStorageService service = new ImageStorageService(tempDir.toString());
        byte[] png = sampleImageBytes("png");

        MockMultipartFile spoofed = new MockMultipartFile("images", "fake.jpg", "image/jpeg", png);
        assertThatThrownBy(() -> service.validate(List.of(spoofed)))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("not a valid JPG or PNG image");

        MockMultipartFile valid = new MockMultipartFile("images", "ok.png", "image/png", png);
        assertThatThrownBy(() -> service.validate(List.of(valid, valid, valid, valid)))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("at most 3 images");
    }

    @Test
    void rejectsPathTraversalOnLoad() throws IOException {
        ImageStorageService service = new ImageStorageService(tempDir.toString());
        assertThatThrownBy(() -> service.load("../secret.png"))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Invalid file name");
    }
}
