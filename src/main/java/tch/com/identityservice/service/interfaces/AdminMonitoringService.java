package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.dto.request.admin.MonitoringFilterRequest;
import tch.com.identityservice.dto.response.admin.*;
import tch.com.identityservice.entity.User;

import java.io.OutputStream;

public interface AdminMonitoringService {

    /**
     * Lấy tổng quan Dashboard
     */
    DashboardSummaryResponse getDashboardSummary();

    /**
     * Lấy báo cáo doanh số
     */
    SalesReportResponse getSalesReport(MonitoringFilterRequest filter);

    /**
     * Lấy báo cáo đơn hàng
     */
    OrderReportResponse getOrderReport(MonitoringFilterRequest filter);

    /**
     * Lấy báo cáo xu hướng thị trường
     */
    MarketTrendResponse getMarketTrend(MonitoringFilterRequest filter);

    /**
     * Lấy báo cáo hiệu suất hệ thống
     */
    SystemPerformanceResponse getSystemPerformance(MonitoringFilterRequest filter);

    /**
     * Xuất báo cáo doanh số ra file
     * 
     * @param filter       Bộ lọc
     * @param format       Định dạng file (PDF/Excel)
     * @param outputStream Luồng đầu ra
     * @return true nếu xuất thành công, false nếu thất bại
     */
    boolean exportSalesReport(MonitoringFilterRequest filter, String format, OutputStream outputStream);

    /**
     * Xuất báo cáo đơn hàng ra file
     * 
     * @param filter       Bộ lọc
     * @param format       Định dạng file (PDF/Excel)
     * @param outputStream Luồng đầu ra
     * @return true nếu xuất thành công, false nếu thất bại
     */
    boolean exportOrderReport(MonitoringFilterRequest filter, String format, OutputStream outputStream);

    /**
     * Xuất báo cáo xu hướng thị trường ra file
     * 
     * @param filter       Bộ lọc
     * @param format       Định dạng file (PDF/Excel)
     * @param outputStream Luồng đầu ra
     * @return true nếu xuất thành công, false nếu thất bại
     */
    boolean exportMarketTrendReport(MonitoringFilterRequest filter, String format, OutputStream outputStream);

    String exportSalesReport(MonitoringFilterRequest filter, String format);

    String exportOrderReport(MonitoringFilterRequest filter, String format);

    String exportMarketTrendReport(MonitoringFilterRequest filter, String format);
}