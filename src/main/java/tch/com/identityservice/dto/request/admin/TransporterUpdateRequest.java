package tch.com.identityservice.dto.request.admin;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.Transporter;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransporterUpdateRequest {

    @NotNull(message = "Mã đơn vị vận chuyển không được để trống")
    private Integer transporterId;

    @Size(min = 2, max = 100, message = "Tên công ty phải từ 2 đến 100 ký tự")
    private String companyName;

    @Size(max = 255, message = "Thông tin liên hệ không được quá 255 ký tự")
    private String contactInfo;

    @Size(max = 255, message = "Khu vực hoạt động không được quá 255 ký tự")
    private String serviceArea;

    @Size(max = 100, message = "Loại phương tiện không được quá 100 ký tự")
    private String vehicleType;

    private Integer vehicleCapacity;

    private Transporter.TransporterStatus status;
}