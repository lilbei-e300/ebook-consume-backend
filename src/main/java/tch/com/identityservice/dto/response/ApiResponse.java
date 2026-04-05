package tch.com.identityservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
    private int code;
    private String message;
    private T data;

    /**
     * Tạo phản hồi API thành công
     * 
     * @param <T>     Kiểu dữ liệu trả về
     * @param data    Dữ liệu trả về
     * @param message Thông báo
     * @return Phản hồi API thành công
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(200, message, data);
    }

    /**
     * Tạo phản hồi API thất bại
     * 
     * @param <T>     Kiểu dữ liệu trả về
     * @param message Thông báo lỗi
     * @return Phản hồi API thất bại
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(500, message, null);
    }

    /**
     * Tạo phản hồi API thất bại với mã lỗi tùy chỉnh
     * 
     * @param <T>     Kiểu dữ liệu trả về
     * @param code    Mã lỗi HTTP
     * @param message Thông báo lỗi
     * @return Phản hồi API thất bại
     */
    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}