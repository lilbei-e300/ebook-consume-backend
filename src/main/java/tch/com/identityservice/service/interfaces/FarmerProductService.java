package tch.com.identityservice.service.interfaces;

import org.springframework.web.multipart.MultipartFile;
import tch.com.identityservice.dto.request.farmer.ProductRequest;
import tch.com.identityservice.dto.request.farmer.ProductSellStatusUpdateRequest;
import tch.com.identityservice.dto.request.farmer.SellProductRequest;
import tch.com.identityservice.dto.response.farmer.ProductListResponse;
import tch.com.identityservice.dto.response.farmer.ProductResponse;
import tch.com.identityservice.dto.response.farmer.ProductStatusResponse;
import tch.com.identityservice.dto.response.farmer.SellableProductListResponse;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.entity.Product.SellStatus;
import tch.com.identityservice.entity.User;

import java.util.List;

public interface FarmerProductService {

        // Lấy danh sách sản phẩm của nông dân với phân trang và tìm kiếm
        ProductListResponse getProducts(User farmer, String keyword, String category,
                        String status, int page, int size);

        // Lấy chi tiết sản phẩm
        ProductResponse getProductDetail(User farmer, Integer productId);

        // Lấy sản phẩm theo ID
        Product getProductById(Integer productId);

        // Thêm sản phẩm mới
        ProductResponse createProduct(User farmer, ProductRequest request);

        // Cập nhật thông tin sản phẩm
        ProductResponse updateProduct(User farmer, Integer productId, ProductRequest request);

        // Xóa sản phẩm
        void deleteProduct(User farmer, Integer productId);

        // Upload hình ảnh sản phẩm
        List<String> uploadProductImages(User farmer, Integer productId, List<MultipartFile> images);

        // Lấy danh sách sản phẩm có thể đăng bán (trạng thái SellStatus.draft và đã
        // được phê duyệt bởi admin)
        SellableProductListResponse getSellableProducts(User farmer, String keyword, String category,
                        int page, int size);

        // Đăng bán sản phẩm (đổi trạng thái từ draft -> pending để chờ duyệt)
        ProductStatusResponse sellProduct(User farmer, SellProductRequest request);

        // Cập nhật trạng thái bán (có thể hủy đăng bán, hoặc admin phê duyệt/từ chối)
        ProductStatusResponse updateSellStatus(User farmer, ProductSellStatusUpdateRequest request);

        // Lấy trạng thái đăng bán của sản phẩm
        ProductStatusResponse getProductSellStatus(User farmer, Integer productId);

        // Lấy danh sách sản phẩm đã đăng bán (tất cả các trạng thái ngoại trừ draft)
        ProductListResponse getSellingProducts(User farmer, SellStatus sellStatus,
                        String keyword, int page, int size);
}