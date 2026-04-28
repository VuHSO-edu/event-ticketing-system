package hus.vuhso.event_catalog_service.service;

import hus.vuhso.event_catalog_service.dto.response.FileResponse;
import hus.vuhso.event_catalog_service.entity.ResFile;
import hus.vuhso.event_catalog_service.repository.ResFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileService {

    private final ResFileRepository resFileRepository;

    @Transactional
    public FileResponse uploadFile(MultipartFile file) throws IOException {
        ResFile resFile = ResFile.builder()
                .fileName(file.getOriginalFilename())
                .fileType(file.getContentType())
                .fileData(file.getBytes())
                .fileSize(file.getSize())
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
