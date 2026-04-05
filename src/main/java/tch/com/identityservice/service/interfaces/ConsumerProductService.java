package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.dto.request.consumer.ProductSearchRequest;
import tch.com.identityservice.dto.response.consumer.ProductDetailResponse;
import tch.com.identityservice.dto.response.consumer.ProductSearchResponse;
import tch.com.identityservice.entity.User;

import java.util.List;

public interface ConsumerProductService {

    /**
     * Tìm kiếm sản phẩm theo các tiêu chí
     * 
     * @param request Các tiêu chí tìm kiếm (từ khóa, danh mục, giá, ...)
     * @param user    Người dùng hiện tại (có thể null nếu là khách)
     * @return Kết quả tìm kiếm sản phẩm
     */
    ProductSearchResponse searchProducts(ProductSearchRequest request, User user);

    /**
     * Lấy thông tin chi tiết của sản phẩm
     * 
     * @param productId ID của sản phẩm cần xem chi tiết
     * @param user      Người dùng hiện tại (có thể null nếu là khách)
     * @return Thông tin chi tiết sản phẩm, đánh giá và thông tin nông dân
     */
    ProductDetailResponse getProductDetail(Integer productId, User user);

    /**
     * Lấy danh sách các danh mục sản phẩm phổ biến
     * 
     * @return Danh sách tên các danh mục
     */
    List<String> getPopularCategories();

    /**
     * Lấy danh sách các sản phẩm gợi ý dựa trên lịch sử tìm kiếm/mua hàng
     * 
     * @param user  Người dùng hiện tại
     * @param limit Số lượng sản phẩm tối đa
     * @return Danh sách sản phẩm gợi ý
     */
    List<ProductSearchResponse.ProductDto> getSuggestedProducts(User user, int limit);
}