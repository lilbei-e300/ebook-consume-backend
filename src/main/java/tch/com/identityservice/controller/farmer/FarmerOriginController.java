package tch.com.identityservice.controller.farmer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.response.ApiResponse;
import tch.com.identityservice.entity.*;
import tch.com.identityservice.repository.ProductOriginJourneyRepository;
import tch.com.identityservice.repository.ProductOriginRepository;
import tch.com.identityservice.repository.ProductRepository;
import tch.com.identityservice.service.OriginTraceService;
import tch.com.identityservice.service.UserService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller xử lý các request liên quan đến quản lý thông tin nguồn gốc của
 * nông dân
 */
@RestController
@RequestMapping("/farmer/origins")
@RequiredArgsConstructor
@Tag(name = "Nông dân - Quản lý nguồn gốc", description = "API quản lý thông tin nguồn gốc sản phẩm của nông dân")
public class FarmerOriginController {

    private final OriginTraceService originTraceService;
    private final ProductOriginRepository productOriginRepository;
    private final ProductOriginJourneyRepository productOriginJourneyRepository;
    private final ProductRepository productRepository;
    private final UserService userService;

    @GetMapping("/products")
    @Operation(summary = "Lấy danh sách sản phẩm có thông tin nguồn gốc", description = "Lấy danh sách các sản phẩm của nông dân đã có thông tin nguồn gốc")
    public ResponseEntity<ApiResponse<List<ProductOrigin>>> getProductOrigins(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Farmer farmer = userService.getFarmerFromUser(user);

        List<Product> products = productRepository.findByFarmer(farmer);
        List<ProductOrigin> origins = productOriginRepository.findAllById(
                products.stream().map(Product::getId).toList());

        return ResponseEntity.ok(ApiResponse.success(origins, "Lấy danh sách thông tin nguồn gốc thành công"));
    }

    @PostMapping("/products/{productId}")
    @Operation(summary = "Thêm thông tin nguồn gốc cho sản phẩm", description = "Thêm thông tin chi tiết về nguồn gốc cho sản phẩm")
    public ResponseEntity<ApiResponse<ProductOrigin>> addProductOrigin(
            @PathVariable Integer productId,
            @Valid @RequestBody ProductOrigin productOrigin,
            Authentication authentication) {

        User user = (User) authentication.getPrincipal();
        Farmer farmer = userService.getFarmerFromUser(user);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        // Kiểm tra sản phẩm thuộc về nông dân
        if (!product.getFarmer().getId().equals(farmer.getId())) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error(400, "Không được phép thêm thông tin nguồn gốc cho sản phẩm này"));
        }

        productOrigin.setProduct(product);
        ProductOrigin saved = productOriginRepository.save(productOrigin);

        return ResponseEntity.ok(ApiResponse.success(saved, "Thêm thông tin nguồn gốc thành công"));
    }

    @PutMapping("/products/{productId}")
    @Operation(summary = "Cập nhật thông tin nguồn gốc của sản phẩm", description = "Cập nhật thông tin chi tiết về nguồn gốc cho sản phẩm")
    public ResponseEntity<ApiResponse<ProductOrigin>> updateProductOrigin(
            @PathVariable Integer productId,
            @Valid @RequestBody ProductOrigin productOrigin,
            Authentication authentication) {

        User user = (User) authentication.getPrincipal();
        Farmer farmer = userService.getFarmerFromUser(user);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        // Kiểm tra sản phẩm thuộc về nông dân
        if (!product.getFarmer().getId().equals(farmer.getId())) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error(400, "Không được phép cập nhật thông tin nguồn gốc cho sản phẩm này"));
        }

        ProductOrigin existing = productOriginRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin nguồn gốc cho sản phẩm này"));

        // Cập nhật thông tin
        existing.setFarmingArea(productOrigin.getFarmingArea());
        existing.setCertification(productOrigin.getCertification());
        existing.setPlantingDate(productOrigin.getPlantingDate());
        existing.setHarvestDate(productOrigin.getHarvestDate());
        existing.setFarmingMethod(productOrigin.getFarmingMethod());
        existing.setFertilizerInfo(productOrigin.getFertilizerInfo());
        existing.setPesticideInfo(productOrigin.getPesticideInfo());
        existing.setSoilType(productOrigin.getSoilType());
        existing.setWaterSource(productOrigin.getWaterSource());
        existing.setStorageMethod(productOrigin.getStorageMethod());
        existing.setPackagingInfo(productOrigin.getPackagingInfo());

        ProductOrigin saved = productOriginRepository.save(existing);

        return ResponseEntity.ok(ApiResponse.success(saved, "Cập nhật thông tin nguồn gốc thành công"));
    }

    @PostMapping("/products/{productId}/journey")
    @Operation(summary = "Thêm giai đoạn mới vào hành trình sản phẩm", description = "Thêm thông tin về một giai đoạn mới trong hành trình sản phẩm")
    public ResponseEntity<ApiResponse<ProductOriginJourney>> addJourneyStage(
            @PathVariable Integer productId,
            @Valid @RequestBody ProductOriginJourney journey,
            Authentication authentication) {

        User user = (User) authentication.getPrincipal();
        Farmer farmer = userService.getFarmerFromUser(user);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        // Kiểm tra sản phẩm thuộc về nông dân
        if (!product.getFarmer().getId().equals(farmer.getId())) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error(400, "Không được phép thêm thông tin hành trình cho sản phẩm này"));
        }

        journey.setProduct(product);
        if (journey.getTimestamp() == null) {
            journey.setTimestamp(LocalDateTime.now());
        }

        ProductOriginJourney saved = productOriginJourneyRepository.save(journey);

        return ResponseEntity.ok(ApiResponse.success(saved, "Thêm giai đoạn hành trình thành công"));
    }

    @GetMapping("/products/{productId}/journey")
    @Operation(summary = "Lấy danh sách hành trình của sản phẩm", description = "Lấy thông tin chi tiết về hành trình của sản phẩm từ nông trại đến người tiêu dùng")
    public ResponseEntity<ApiResponse<List<ProductOriginJourney>>> getProductJourney(
            @PathVariable Integer productId,
            Authentication authentication) {

        User user = (User) authentication.getPrincipal();
        Farmer farmer = userService.getFarmerFromUser(user);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        // Kiểm tra sản phẩm thuộc về nông dân
        if (!product.getFarmer().getId().equals(farmer.getId())) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error(400, "Không được phép xem thông tin hành trình cho sản phẩm này"));
        }

        List<ProductOriginJourney> journeys = productOriginJourneyRepository
                .findByProductIdOrderByTimestampAsc(productId);

        return ResponseEntity.ok(ApiResponse.success(journeys, "Lấy thông tin hành trình sản phẩm thành công"));
    }
}