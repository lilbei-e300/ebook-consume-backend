package tch.com.identityservice.service.interfaces;

import org.springframework.data.domain.Page;
import tch.com.identityservice.dto.request.admin.TransporterAllocationRequest;
import tch.com.identityservice.dto.request.admin.TransporterFilterRequest;
import tch.com.identityservice.dto.request.admin.TransporterReviewRequest;
import tch.com.identityservice.dto.request.admin.TransporterUpdateRequest;
import tch.com.identityservice.dto.response.admin.OrderDeliveryStatusResponse;
import tch.com.identityservice.dto.response.admin.TransporterDetailResponse;
import tch.com.identityservice.dto.response.admin.TransporterListResponse;

import java.util.List;

public interface AdminTransporterService {

    /**
     * Lấy danh sách đơn vị vận chuyển theo bộ lọc
     * 
     * @param filterRequest Bộ lọc để tìm kiếm đơn vị vận chuyển
     * @return Danh sách đơn vị vận chuyển được phân trang
     */
    TransporterListResponse getTransporters(TransporterFilterRequest filterRequest);

    /**
     * Lấy thông tin chi tiết đơn vị vận chuyển theo ID
     * 
     * @param transporterId ID của đơn vị vận chuyển
     * @return Thông tin chi tiết đơn vị vận chuyển
     */
    TransporterDetailResponse getTransporterDetail(Integer transporterId);

    /**
     * Cập nhật thông tin đơn vị vận chuyển
     * 
     * @param updateRequest Thông tin cập nhật đơn vị vận chuyển
     * @return Thông tin chi tiết đơn vị vận chuyển sau khi cập nhật
     */
    TransporterDetailResponse updateTransporter(TransporterUpdateRequest updateRequest);

    /**
     * Phân bổ đơn hàng cho đơn vị vận chuyển
     * 
     * @param allocationRequest Thông tin phân bổ đơn hàng
     * @return Thông tin chi tiết đơn vị vận chuyển sau khi phân bổ
     */
    TransporterDetailResponse allocateOrderToTransporter(TransporterAllocationRequest allocationRequest);

    /**
     * Đánh giá đơn vị vận chuyển
     * 
     * @param reviewRequest Thông tin đánh giá đơn vị vận chuyển
     * @return ID của đánh giá đã được tạo
     */
    Long reviewTransporter(TransporterReviewRequest reviewRequest);

    /**
     * Xem trạng thái giao hàng của đơn hàng
     * 
     * @param orderId ID của đơn hàng
     * @return Thông tin trạng thái giao hàng
     */
    OrderDeliveryStatusResponse getOrderDeliveryStatus(Integer orderId);

    /**
     * Lấy lịch sử giao hàng của đơn vị vận chuyển
     * 
     * @param transporterId ID của đơn vị vận chuyển
     * @param page          Trang hiện tại
     * @param size          Kích thước trang
     * @return Danh sách lịch sử giao hàng
     */
    List<OrderDeliveryStatusResponse> getTransporterDeliveryHistory(Integer transporterId, int page, int size);

    /**
     * Lấy danh sách đơn vị vận chuyển có xếp hạng cao nhất
     * 
     * @param limit Số lượng đơn vị vận chuyển cần lấy
     * @return Danh sách đơn vị vận chuyển có xếp hạng cao nhất
     */
    List<TransporterListResponse.TransporterSummary> getTopRatedTransporters(int limit);

    /**
     * Lấy danh sách đơn vị vận chuyển khả dụng tại khu vực cụ thể
     * 
     * @param serviceArea Khu vực cần tìm kiếm
     * @return Danh sách đơn vị vận chuyển khả dụng
     */
    List<TransporterListResponse.TransporterSummary> getAvailableTransportersByArea(String serviceArea);
}