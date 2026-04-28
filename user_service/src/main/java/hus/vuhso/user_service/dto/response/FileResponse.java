package hus.vuhso.user_service.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FileResponse {
    private Long id;
    private String fileName;
    private String fileType;
    private Long fileSize;
}