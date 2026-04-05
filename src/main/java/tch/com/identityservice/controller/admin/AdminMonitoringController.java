package tch.com.identityservice.controller.admin;

import lombok.RequiredArgsConstructor;

import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.admin.MonitoringFilterRequest;
import tch.com.identityservice.dto.response.admin.*;
import tch.com.identityservice.service.interfaces.AdminMonitoringService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/admin/monitoring")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@PreAuthorize("hasRole('ADMIN')")
public class AdminMonitoringController {

    AdminMonitoringService adminMonitoringService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary() {
        return ResponseEntity.ok(adminMonitoringService.getDashboardSummary());
    }

    @PostMapping("/sales")
    public ResponseEntity<SalesReportResponse> getSalesReport(@RequestBody MonitoringFilterRequest filter) {
        return ResponseEntity.ok(adminMonitoringService.getSalesReport(filter));
    }

    @PostMapping("/orders")
    public ResponseEntity<OrderReportResponse> getOrderReport(@RequestBody MonitoringFilterRequest filter) {
        return ResponseEntity.ok(adminMonitoringService.getOrderReport(filter));
    }

    @PostMapping("/market-trends")
    public ResponseEntity<MarketTrendResponse> getMarketTrend(@RequestBody MonitoringFilterRequest filter) {
        return ResponseEntity.ok(adminMonitoringService.getMarketTrend(filter));
    }

    @PostMapping("/performance")
    public ResponseEntity<SystemPerformanceResponse> getSystemPerformance(@RequestBody MonitoringFilterRequest filter) {
        return ResponseEntity.ok(adminMonitoringService.getSystemPerformance(filter));
    }

    @GetMapping("/export/sales")
    public ResponseEntity<String> exportSalesReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String period,
            @RequestParam(defaultValue = "pdf") String format) {
        try {
            MonitoringFilterRequest filter = new MonitoringFilterRequest();
            filter.setStartDate(startDate);
            filter.setEndDate(endDate);
            filter.setPeriod(period);
            String fileUrl = adminMonitoringService.exportSalesReport(filter, format);
            return ResponseEntity.ok(fileUrl);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi xuất báo cáo doanh số: " + e.getMessage());
        }
    }

    @GetMapping("/export/orders")
    public ResponseEntity<String> exportOrderReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String period,
            @RequestParam(defaultValue = "pdf") String format) {
        try {
            MonitoringFilterRequest filter = new MonitoringFilterRequest();
            filter.setStartDate(startDate);
            filter.setEndDate(endDate);
            filter.setPeriod(period);
            String fileUrl = adminMonitoringService.exportOrderReport(filter, format);
            return ResponseEntity.ok(fileUrl);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi xuất báo cáo đơn hàng: " + e.getMessage());
        }
    }

    @GetMapping("/export/market-trends")
    public ResponseEntity<String> exportMarketTrendReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String period,
            @RequestParam(defaultValue = "pdf") String format) {
        try {
            MonitoringFilterRequest filter = new MonitoringFilterRequest();
            filter.setStartDate(startDate);
            filter.setEndDate(endDate);
            filter.setPeriod(period);
            String fileUrl = adminMonitoringService.exportMarketTrendReport(filter, format);
            return ResponseEntity.ok(fileUrl);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi xuất báo cáo xu hướng thị trường: " + e.getMessage());
        }
    }

    // Helper method to generate filename
    private String generateFilename(String prefix, String format) {
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        return prefix + "_" + now.format(formatter) + "." + format.toLowerCase();
    }
}