package tch.com.identityservice.dto.response.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketReportResponse {
    private String reportId;
    private String reportName;
    private String reportFormat; // pdf, excel
    private String reportUrl;
    private Long fileSize;
    private LocalDateTime generatedAt;
    private Boolean sentByEmail;
    private String emailAddress;
    private String reportType; // overview, trend, revenue, complete
}