package hus.vuhso.event_catalog_service.service;

import hus.vuhso.event_catalog_service.dto.response.FileResponse;
import hus.vuhso.event_catalog_service.entity.ResFile;
import hus.vuhso.event_catalog_service.repository.ResFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileService {

    private final ResFileRepository resFileRepository;

    private static final int MAX_WIDTH = 1200;
    private static final int MAX_HEIGHT = 1200;
    private static final float COMPRESSION_QUALITY = 0.7f;

    @Transactional
    public FileResponse uploadFile(MultipartFile file) throws IOException {
        byte[] compressedData = compressImage(file.getBytes(), file.getContentType());

        ResFile resFile = ResFile.builder()
                .fileName(file.getOriginalFilename())
                .fileType(file.getContentType())
                .fileData(compressedData)
                .fileSize((long) compressedData.length)
                .isDeleted("N")
                .build();

        ResFile saved = resFileRepository.save(resFile);

        return FileResponse.builder()
                .id(saved.getId())
                .fileName(saved.getFileName())
                .fileType(saved.getFileType())
                .fileSize(saved.getFileSize())
                .build();
    }

    private byte[] compressImage(byte[] imageData, String contentType) throws IOException {
        if (!contentType.startsWith("image/")) {
            return imageData;
        }

        ByteArrayInputStream inputStream = new ByteArrayInputStream(imageData);
        BufferedImage originalImage = ImageIO.read(inputStream);

        if (originalImage == null) {
            return imageData;
        }

        int orientation = getExifOrientation(imageData);
        originalImage = rotateByExifOrientation(originalImage, orientation);

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        if (width > MAX_WIDTH || height > MAX_HEIGHT) {
            float scale = Math.min(
                    (float) MAX_WIDTH / width,
                    (float) MAX_HEIGHT / height
            );

            int newWidth = (int) (width * scale);
            int newHeight = (int) (height * scale);

            BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = resizedImage.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
            g.dispose();

            originalImage = resizedImage;
        }

        String formatName = getFormatName(contentType);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        ImageIO.write(originalImage, formatName, outputStream);

        return outputStream.toByteArray();
    }

    private String getFormatName(String contentType) {
        return switch (contentType) {
            case "image/png" -> "PNG";
            case "image/gif" -> "GIF";
            case "image/webp" -> "WEBP";
            default -> "JPEG";
        };
    }

    private int getExifOrientation(byte[] imageData) {
        return extractOrientation(imageData);
    }

    private int extractOrientation(byte[] data) {
        int exifIfd = findExifIFD(data);
        if (exifIfd > 0 && exifIfd + 2 < data.length) {
            int count = ((data[exifIfd] & 0xFF)) | ((data[exifIfd + 1] & 0xFF) << 8);
            for (int i = 0; i < count; i++) {
                int offset = exifIfd + 2 + i * 12;
                if (offset + 12 > data.length) break;
                int tag = ((data[offset] & 0xFF)) | ((data[offset + 1] & 0xFF) << 8);
                if (tag == 0x0112) {
                    return ((data[offset + 9] & 0xFF)) | ((data[offset + 10] & 0xFF) << 8);
                }
            }
        }
        return 1;
    }

    private int findExifIFD(byte[] data) {
        for (int i = 2; i < data.length - 8; i++) {
            if (data[i] == 'E' && data[i + 1] == 'x' && data[i + 2] == 'i'
                    && data[i + 3] == 'f' && data[i + 4] == 0 && data[i + 5] == 0) {
                return i + 6;
            }
        }
        return -1;
    }

    private BufferedImage rotateByExifOrientation(BufferedImage image, int orientation) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage rotated;

        switch (orientation) {
            case 3:
                rotated = new BufferedImage(width, height, image.getType() == BufferedImage.TYPE_CUSTOM ? BufferedImage.TYPE_INT_RGB : image.getType());
                Graphics2D g3 = rotated.createGraphics();
                g3.translate(width, height);
                g3.rotate(Math.PI);
                g3.drawImage(image, 0, 0, null);
                g3.dispose();
                return rotated;
            case 6:
                rotated = new BufferedImage(height, width, image.getType() == BufferedImage.TYPE_CUSTOM ? BufferedImage.TYPE_INT_RGB : image.getType());
                Graphics2D g6 = rotated.createGraphics();
                g6.translate(height, 0);
                g6.rotate(Math.PI / 2);
                g6.drawImage(image, 0, 0, null);
                g6.dispose();
                return rotated;
            case 8:
                rotated = new BufferedImage(height, width, image.getType() == BufferedImage.TYPE_CUSTOM ? BufferedImage.TYPE_INT_RGB : image.getType());
                Graphics2D g8 = rotated.createGraphics();
                g8.translate(0, width);
                g8.rotate(-Math.PI / 2);
                g8.drawImage(image, 0, 0, null);
                g8.dispose();
                return rotated;
            default:
                return image;
        }
    }

    public ResFile getFileById(Long id) {
        return resFileRepository.findById(id)
                .filter(f -> "N".equals(f.getIsDeleted()))
                .orElse(null);
    }

    public List<FileResponse> getAllFiles() {
        return resFileRepository.findByIsDeleted("N").stream()
                .map(f -> FileResponse.builder()
                        .id(f.getId())
                        .fileName(f.getFileName())
                        .fileType(f.getFileType())
                        .fileSize(f.getFileSize())
                        .build())
                .toList();
    }

    @Transactional
    public void deleteFile(Long id) {
        resFileRepository.findById(id).ifPresent(file -> {
            file.setIsDeleted("Y");
            resFileRepository.save(file);
        });
    }
}