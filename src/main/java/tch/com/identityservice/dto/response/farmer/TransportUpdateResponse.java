package tch.com.identityservice.dto.response.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransportUpdateResponse {
    private Integer id;
    private String transporterName;
    private String transporterPhone;
    private String status;
    private LocalDateTime updateTime;
    private String issueDescription;
    private List<String> issueImages;
}