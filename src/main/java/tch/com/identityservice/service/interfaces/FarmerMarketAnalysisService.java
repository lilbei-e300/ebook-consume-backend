package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.dto.request.farmer.MarketAnalysisFilterRequest;
import tch.com.identityservice.dto.response.farmer.MarketOverviewResponse;
import tch.com.identityservice.dto.response.farmer.MarketReportResponse;
import tch.com.identityservice.dto.response.farmer.MarketTrendResponse;
import tch.com.identityservice.dto.response.farmer.RevenueAnalysisResponse;
import tch.com.identityservice.entity.User;

public interface FarmerMarketAnalysisService {

    /**
     * Lấy tổng quan thị trường (dashboard)
     * 
     * @param farmer Nông dân đăng nhập
     * @return Dữ liệu tổng quan thị trường
     */
    MarketOverviewResponse getMarketOverview(User farmer);

    /**
     * Lấy xu hướng thị trường
     * 
     * @param farmer        Nông dân đăng nhập
     * @param filterRequest Các tiêu chí lọc dữ liệu
     * @return Dữ liệu xu hướng thị trường
     */
    MarketTrendResponse getMarketTrends(User farmer, MarketAnalysisFilterRequest filterRequest);

    /**
     * Lấy phân tích doanh thu
     * 
     * @param farmer        Nông dân đăng nhập
     * @param filterRequest Các tiêu chí lọc dữ liệu
     * @return Dữ liệu phân tích doanh thu
     */
    RevenueAnalysisResponse getRevenueAnalysis(User farmer, MarketAnalysisFilterRequest filterRequest);

    /**
     * Xuất báo cáo thị trường
     * 
     * @param farmer        Nông dân đăng nhập
     * @param filterRequest Các tiêu chí báo cáo
     * @return Thông tin về báo cáo đã xuất
     */
    MarketReportResponse exportMarketReport(User farmer, MarketAnalysisFilterRequest filterRequest);

}