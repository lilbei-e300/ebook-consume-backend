package tch.com.identityservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private int code;
    private String message;
    private T data;

    /**
     * Tạo một phản hồi thành công
     * 
     * @param data Dữ liệu trả về
     * @param <T>  Kiểu dữ liệu
     * @return Đối tượng ApiResponse
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.OK.value())
                .message("Thành công")
                .data(data)
                .build();
    }

    /**
     * Tạo một phản hồi thành công với thông báo tùy chỉnh
     * 
     * @param data    Dữ liệu trả về
     * @param message Thông báo
     * @param <T>     Kiểu dữ liệu
     * @return Đối tượng ApiResponse
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Tạo một phản hồi lỗi
     * 
     * @param message Thông báo lỗi
     * @param <T>     Kiểu dữ liệu
     * @return Đối tượng ApiResponse
     */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.BAD_REQUEST.value())
                .message(message)
                .build();
    }

    /**
     * Tạo một phản hồi lỗi với mã trạng thái tùy chỉnh
     * 
     * @param message Thông báo lỗi
     * @param status  Mã trạng thái HTTP
     * @param <T>     Kiểu dữ liệu
     * @return Đối tượng ApiResponse
     */
    public static <T> ApiResponse<T> error(String message, HttpStatus status) {
        return ApiResponse.<T>builder()
                .code(status.value())
                .message(message)
                .build();
    }
}