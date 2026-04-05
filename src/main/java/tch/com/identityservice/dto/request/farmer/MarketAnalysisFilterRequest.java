package tch.com.identityservice.dto.request.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketAnalysisFilterRequest {
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer productId;
    private String period; // day, week, month, year
    private String reportFormat; // pdf, excel
    private Boolean sendEmail; // true, false
}