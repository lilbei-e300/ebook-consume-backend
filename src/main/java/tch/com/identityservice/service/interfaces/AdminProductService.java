package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.dto.request.admin.ProductActionRequest;
import tch.com.identityservice.dto.request.admin.ProductEditRequest;
import tch.com.identityservice.dto.request.admin.ProductSearchRequest;
import tch.com.identityservice.dto.request.admin.ProductSellApprovalRequest;
import tch.com.identityservice.dto.response.admin.AdminProductListResponse;
import tch.com.identityservice.dto.response.admin.AdminProductResponse;
import tch.com.identityservice.dto.response.admin.PendingSellProductListResponse;
import tch.com.identityservice.dto.response.admin.PendingSellProductResponse;
import tch.com.identityservice.entity.User;

public interface AdminProductService {

    /**
     * Lấy danh sách sản phẩm với các điều kiện lọc và phân trang
     */
    AdminProductListResponse getProducts(ProductSearchRequest request);

    /**
     * Lấy thông tin chi tiết của một sản phẩm
     */
    AdminProductResponse getProductDetail(Integer productId);

    /**
     * Duyệt hoặc từ chối sản phẩm
     */
    AdminProductResponse reviewProduct(User admin, ProductActionRequest request);

    /**
     * Chỉnh sửa thông tin sản phẩm
     */
    AdminProductResponse editProduct(User admin, Integer productId, ProductEditRequest request);

    /**
     * Xóa sản phẩm khỏi hệ thống
     */
    void deleteProduct(User admin, ProductActionRequest request);

    /**
     * Kiểm tra và xác thực thông tin nguồn gốc sản phẩm
     */
    AdminProductResponse verifyProductOrigin(User admin, Integer productId, boolean isVerified, String notes);

    /**
     * Lấy danh sách sản phẩm chờ duyệt đăng bán
     */
    PendingSellProductListResponse getPendingSellProducts(String keyword, String category, int page, int size);

    /**
     * Lấy chi tiết sản phẩm chờ duyệt đăng bán
     */
    PendingSellProductResponse getPendingSellProductDetail(Integer productId);

    /**
     * Duyệt hoặc từ chối yêu cầu đăng bán sản phẩm
     */
    PendingSellProductResponse reviewSellRequest(User admin, ProductSellApprovalRequest request);
}