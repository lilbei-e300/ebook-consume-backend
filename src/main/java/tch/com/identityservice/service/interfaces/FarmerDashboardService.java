package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.dto.response.farmer.FarmerDashboardResponse;

public interface FarmerDashboardService {
    /**
     * Lấy thông tin tổng quan dashboard cho farmer
     * 
     * @param farmerId ID của farmer
     * @return Thông tin dashboard
     */
    FarmerDashboardResponse getDashboardSummary(String farmerId);
}