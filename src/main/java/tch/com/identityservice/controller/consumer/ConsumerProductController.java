package tch.com.identityservice.controller.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.consumer.ProductSearchRequest;
import tch.com.identityservice.dto.response.ApiResponse;
import tch.com.identityservice.dto.response.consumer.ProductDetailResponse;
import tch.com.identityservice.dto.response.consumer.ProductSearchResponse;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.service.interfaces.ConsumerProductService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Slf4j
public class ConsumerProductController {

        private final ConsumerProductService consumerProductService;

        /**
         * Tìm kiếm sản phẩm theo các tiêu chí
         * 
         * @param keyword       Từ khóa tìm kiếm
         * @param category      Danh mục sản phẩm
         * @param origin        Nguồn gốc sản phẩm
         * @param minPrice      Giá tối thiểu
         * @param maxPrice      Giá tối đa
         * @param sortBy        Trường để sắp xếp
         * @param sortDirection Hướng sắp xếp (asc/desc)
         * @param page          Trang hiện tại
         * @param size          Số lượng sản phẩm mỗi trang
         * @param user          Người dùng hiện tại (có thể null)
         * @return Kết quả tìm kiếm sản phẩm
         */
        @GetMapping("/search")
        public ResponseEntity<ApiResponse<ProductSearchResponse>> searchProducts(
                        @RequestParam(required = false) String keyword,
                        @RequestParam(required = false) String category,
                        @RequestParam(required = false) String origin,
                        @RequestParam(required = false) BigDecimal minPrice,
                        @RequestParam(required = false) BigDecimal maxPrice,
                        @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
                        @RequestParam(required = false, defaultValue = "desc") String sortDirection,
                        @RequestParam(required = false, defaultValue = "0") Integer page,
                        @RequestParam(required = false, defaultValue = "20") Integer size,
                        @AuthenticationPrincipal User user) {

                log.info("=== API ĐƯỢC GỌI: /products/search ===");
                log.info("Các tham số: keyword={}, category={}, origin={}, minPrice={}, maxPrice={}, sort={} {}, page={}, size={}",
                                keyword, category, origin, minPrice, maxPrice, sortBy, sortDirection, page, size);
                log.info("User đã đăng nhập: {}", user != null ? user.getUsername() : "không có");

                // Tạo đối tượng request từ các tham số
                ProductSearchRequest request = ProductSearchRequest.builder()
                                .keyword(keyword)
                                .category(category)
                                .origin(origin)
                                .minPrice(minPrice)
                                .maxPrice(maxPrice)
                                .sortBy(sortBy)
                                .sortDirection(sortDirection)
                                .page(page)
                                .size(size)
                                .build();

                log.debug("Created search request: {}", request);

                // Gọi service để thực hiện tìm kiếm
                ProductSearchResponse response = consumerProductService.searchProducts(request, user);

                log.info("Found {} products matching the criteria", response.getTotalProducts());

                // Tạo response
                return ResponseEntity.ok(ApiResponse.success(response, "Tìm kiếm sản phẩm thành công"));
        }

        /**
         * Xem thông tin chi tiết của sản phẩm
         * 
         * @param productId ID của sản phẩm cần xem
         * @param user      Người dùng hiện tại (có thể null nếu là khách)
         * @return Thông tin chi tiết sản phẩm, đánh giá và thông tin nông dân
         */
        @GetMapping("/{productId}")
        public ResponseEntity<ApiResponse<ProductDetailResponse>> getProductDetail(
                        @PathVariable Integer productId,
                        @AuthenticationPrincipal User user) {

                log.info("=== API ĐƯỢC GỌI: /products/{} ===", productId);
                log.info("User đã đăng nhập: {}", user != null ? user.getUsername() : "không có");

                try {
                        // Gọi service để lấy chi tiết sản phẩm
                        ProductDetailResponse response = consumerProductService.getProductDetail(productId, user);

                        log.info("Đã tìm thấy sản phẩm: {}", response.getName());

                        return ResponseEntity.ok(ApiResponse.success(response, "Lấy thông tin sản phẩm thành công"));

                } catch (Exception e) {
                        log.error("Lỗi khi lấy thông tin sản phẩm: {}", e.getMessage());
                        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                        .body(ApiResponse.error(HttpStatus.NOT_FOUND.value(),
                                                        "Không thể lấy thông tin sản phẩm: " + e.getMessage()));
                }
        }

        /**
         * Lấy danh sách các danh mục sản phẩm phổ biến
         * 
         * @return Danh sách tên các danh mục
         */
        @GetMapping("/categories")
        public ResponseEntity<ApiResponse<List<String>>> getPopularCategories() {
                log.info("=== API ĐƯỢC GỌI: /products/categories ===");
                log.info("Received request to get popular categories");

                List<String> categories = consumerProductService.getPopularCategories();

                log.info("Returning {} popular categories", categories.size());

                return ResponseEntity.ok(ApiResponse.success(categories, "Lấy danh sách danh mục thành công"));
        }

        /**
         * Lấy danh sách các sản phẩm gợi ý cho người dùng
         * 
         * @param limit Số lượng sản phẩm tối đa
         * @param user  Người dùng hiện tại (có thể null)
         * @return Danh sách sản phẩm gợi ý
         */
        @GetMapping("/suggested")
        public ResponseEntity<ApiResponse<List<ProductSearchResponse.ProductDto>>> getSuggestedProducts(
                        @RequestParam(required = false, defaultValue = "10") Integer limit,
                        @AuthenticationPrincipal User user) {

                log.info("=== API ĐƯỢC GỌI: /products/suggested ===");
                log.info("Received request to get suggested products with limit: {}", limit);
                log.info("User đã đăng nhập: {}", user != null ? user.getUsername() : "không có");

                List<ProductSearchResponse.ProductDto> products = consumerProductService.getSuggestedProducts(user,
                                limit);

                log.info("Returning {} suggested products", products.size());

                return ResponseEntity.ok(ApiResponse.success(products, "Lấy danh sách sản phẩm gợi ý thành công"));
        }
}