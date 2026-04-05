package tch.com.identityservice.dto.request.farmer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateFarmerProfileRequest {

    @NotBlank(message = "Họ và tên không được để trống")
    @Size(max = 100, message = "Họ và tên không được vượt quá 100 ký tự")
    private String fullName;

    @Pattern(regexp = "^[0-9]{10}$", message = "Số điện thoại phải có 10 chữ số")
    private String phone;

    @NotBlank(message = "Địa chỉ không được để trống")
    @Size(max = 255, message = "Địa chỉ không được vượt quá 255 ký tự")
    private String address;

    @Email(message = "Email phải đúng định dạng")
    @NotBlank(message = "Email không được để trống")
    @Size(max = 100, message = "Email không được vượt quá 100 ký tự")
    private String email;

    @NotBlank(message = "Tên trang trại không được để trống")
    @Size(max = 100, message = "Tên trang trại không được vượt quá 100 ký tự")
    private String farmName;

    @NotBlank(message = "Địa chỉ trang trại không được để trống")
    @Size(max = 255, message = "Địa chỉ trang trại không được vượt quá 255 ký tự")
    private String farmAddress;

    @Size(max = 500, message = "Thông tin chứng nhận không được vượt quá 500 ký tự")
    private String certification;

    @Size(max = 1000, message = "Giới thiệu trang trại không được vượt quá 1000 ký tự")
    private String bio;

    // File ảnh đại diện có thể được xử lý riêng thông qua MultipartFile trong
    // controller
}