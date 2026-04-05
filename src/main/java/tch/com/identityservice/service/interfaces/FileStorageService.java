package tch.com.identityservice.service.interfaces;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    /**
     * Lưu trữ file và trả về URL để truy cập file
     * 
     * @param file File cần lưu trữ
     * @param path Đường dẫn lưu trữ (ví dụ: "products/123")
     * @return URL của file đã lưu
     */
    String storeFile(MultipartFile file, String path);

    /**
     * Lưu trữ dữ liệu dạng byte[] và trả về URL để truy cập file
     * 
     * @param bytes       Dữ liệu file dạng byte array
     * @param fileName    Tên file cần lưu trữ
     * @param contentType Loại nội dung của file (MIME type)
     * @return URL của file đã lưu
     */
    String storeFile(byte[] bytes, String fileName, String contentType);

    /**
     * Xóa file theo URL
     * 
     * @param fileUrl URL của file cần xóa
     * @return true nếu xóa thành công, false nếu không
     */
    boolean deleteFile(String fileUrl);
}