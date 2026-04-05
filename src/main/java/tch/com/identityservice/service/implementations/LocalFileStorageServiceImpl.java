package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.service.interfaces.FileStorageService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocalFileStorageServiceImpl implements FileStorageService {

    @Value("${app.file-storage.upload-dir:uploads}")
    private String uploadDir;

    @Value("${app.file-storage.base-url:http://localhost:8080/api/v1/files}")
    private String baseUrl;

    @Override
    public String storeFile(MultipartFile file, String path) {
        try {
            // Kiểm tra file
            if (file == null || file.isEmpty()) {
                log.error("File không được để trống");
                throw new AppException(ErrorCode.INVALID_REQUEST, "File không được để trống");
            }

            // Kiểm tra content type
            String contentType = file.getContentType();
            log.info("Content-Type của file: {}", contentType);

            if (contentType == null) {
                log.error("Content-Type của file là null");
                throw new AppException(ErrorCode.INVALID_REQUEST, "Content-Type của file không được để trống");
            }

            // Tạo tên file duy nhất
            String fileName = StringUtils.cleanPath(file.getOriginalFilename());
            String fileExtension = "";
            if (fileName.contains(".")) {
                fileExtension = fileName.substring(fileName.lastIndexOf("."));
                fileName = fileName.substring(0, fileName.lastIndexOf("."));
            }

            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
            log.info("Tên file sau khi xử lý: {}", uniqueFileName);

            // Tạo thư mục nếu chưa tồn tại
            Path uploadPath = Paths.get(uploadDir, path);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                log.info("Đã tạo thư mục: {}", uploadPath);
            }

            // Lưu file
            Path targetLocation = uploadPath.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            log.info("Đã lưu file tại: {}", targetLocation);

            // Trả về URL
            String fileUrl = baseUrl + "/" + path + "/" + uniqueFileName;
            log.info("URL của file: {}", fileUrl);
            return fileUrl;
        } catch (IOException ex) {
            log.error("Không thể lưu file: {}", ex.getMessage());
            throw new AppException(ErrorCode.INVALID_REQUEST, "Không thể lưu file: " + ex.getMessage());
        }
    }

    @Override
    public String storeFile(byte[] bytes, String fileName, String contentType) {
        try {
            // Lấy phần mở rộng từ tên file
            String fileExtension = "";
            if (fileName.contains(".")) {
                fileExtension = fileName.substring(fileName.lastIndexOf("."));
                fileName = fileName.substring(0, fileName.lastIndexOf("."));
            }

            // Tạo tên file duy nhất
            String uniqueFileName = fileName + "_" + UUID.randomUUID().toString() + fileExtension;

            // Xác định thư mục lưu trữ cho từng loại file
            String path = "common";
            if (contentType != null) {
                if (contentType.startsWith("image/")) {
                    path = "images";
                } else if (contentType.startsWith("video/")) {
                    path = "videos";
                } else if (contentType.startsWith("application/pdf")) {
                    path = "documents";
                }
            }

            // Tạo thư mục nếu chưa tồn tại
            Path uploadPath = Paths.get(uploadDir, path);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Lưu file
            Path targetLocation = uploadPath.resolve(uniqueFileName);
            Files.write(targetLocation, bytes);

            // Trả về URL
            return baseUrl + "/" + path + "/" + uniqueFileName;
        } catch (IOException ex) {
            log.error("Không thể lưu file: {}", ex.getMessage());
            throw new AppException(ErrorCode.INVALID_REQUEST, "Không thể lưu file từ byte array: " + ex.getMessage());
        }
    }

    @Override
    public boolean deleteFile(String fileUrl) {
        try {
            // Lấy đường dẫn tương đối từ URL
            String relativePath = fileUrl.substring(baseUrl.length() + 1);

            // Tạo đường dẫn đầy đủ
            Path filePath = Paths.get(uploadDir, relativePath);

            // Xóa file
            return Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            log.error("Không thể xóa file: {}", ex.getMessage());
            return false;
        }
    }
}