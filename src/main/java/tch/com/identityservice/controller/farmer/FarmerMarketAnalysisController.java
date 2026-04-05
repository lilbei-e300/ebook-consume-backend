package tch.com.identityservice.controller.farmer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.ApiResponse;
import tch.com.identityservice.dto.request.farmer.MarketAnalysisFilterRequest;
import tch.com.identityservice.dto.response.farmer.MarketReportResponse;
import tch.com.identityservice.dto.response.farmer.MarketOverviewResponse;
import tch.com.identityservice.dto.response.farmer.MarketTrendResponse;
import tch.com.identityservice.dto.response.farmer.RevenueAnalysisResponse;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.service.interfaces.FarmerMarketAnalysisService;

import java.time.LocalDate;

@RestController
@RequestMapping("/farmer/market-analysis")
@RequiredArgsConstructor
@Slf4j
public class FarmerMarketAnalysisController {

    private final FarmerMarketAnalysisService marketAnalysisService;

    /**
     * Lấy tổng quan thị trường (dashboard)
     */
    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<MarketOverviewResponse>> getMarketOverview(
            @AuthenticationPrincipal User farmer) {

        MarketOverviewResponse response = marketAnalysisService.getMarketOverview(farmer);

        ApiResponse<MarketOverviewResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Lấy thông tin tổng quan thị trường thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Lấy xu hướng thị trường (market trends)
     */
    @GetMapping("/trends")
    public ResponseEntity<ApiResponse<MarketTrendResponse>> getMarketTrends(
            @AuthenticationPrincipal User farmer,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String period) {

        MarketAnalysisFilterRequest filterRequest = MarketAnalysisFilterRequest.builder()
                .startDate(startDate)
                .endDate(endDate)
                .period(period)
                .build();

        MarketTrendResponse response = marketAnalysisService.getMarketTrends(farmer, filterRequest);

        ApiResponse<MarketTrendResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Lấy xu hướng thị trường thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Lấy phân tích doanh thu (revenue analysis)
     */
    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<RevenueAnalysisResponse>> getRevenueAnalysis(
            @AuthenticationPrincipal User farmer,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer productId,
            @RequestParam(required = false) String period) {

        MarketAnalysisFilterRequest filterRequest = MarketAnalysisFilterRequest.builder()
                .startDate(startDate)
                .endDate(endDate)
                .productId(productId)
                .period(period)
                .build();

        RevenueAnalysisResponse response = marketAnalysisService.getRevenueAnalysis(farmer, filterRequest);

        ApiResponse<RevenueAnalysisResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Lấy phân tích doanh thu thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Xuất báo cáo thị trường
     */
    @PostMapping("/export-report")
    public ResponseEntity<ApiResponse<MarketReportResponse>> exportMarketReport(
            @AuthenticationPrincipal User farmer,
            @RequestBody MarketAnalysisFilterRequest filterRequest) {

        MarketReportResponse response = marketAnalysisService.exportMarketReport(farmer, filterRequest);

        ApiResponse<MarketReportResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Xuất báo cáo thị trường thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }
}