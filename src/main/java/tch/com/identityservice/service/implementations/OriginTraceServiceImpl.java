package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.response.origin.ProductOriginDto;
import tch.com.identityservice.entity.*;
import tch.com.identityservice.exception.ResourceNotFoundException;
import tch.com.identityservice.repository.*;
import tch.com.identityservice.service.OriginTraceService;
import tch.com.identityservice.service.interfaces.SystemLogService;
import tch.com.identityservice.util.QrCodeGenerator;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Implementation của OriginTraceService
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OriginTraceServiceImpl implements OriginTraceService {

        private final ProductRepository productRepository;
        private final OrderRepository orderRepository;
        private final OrderItemRepository orderItemRepository;
        private final ProductOriginRepository productOriginRepository;
        private final ProductOriginJourneyRepository productOriginJourneyRepository;
        private final SystemLogService systemLogService;
        private final QrCodeGenerator qrCodeGenerator;

        @Override
        @Transactional(readOnly = true)
        public ProductOriginDto traceByQrCode(String qrCode) {
                log.info("Truy xuất nguồn gốc sản phẩm bằng mã QR: {}", qrCode);

                // Tìm sản phẩm bằng mã QR
                Product product = productRepository.findByQrCode(qrCode)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy sản phẩm với mã QR: " + qrCode));

                return getProductOriginInfo(product);
        }

        @Override
        @Transactional(readOnly = true)
        public ProductOriginDto traceByProductId(Integer productId) {
                log.info("Truy xuất nguồn gốc sản phẩm bằng ID: {}", productId);

                // Tìm sản phẩm bằng ID
                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy sản phẩm với ID: " + productId));

                return getProductOriginInfo(product);
        }

        @Override
        @Transactional(readOnly = true)
        public ProductOriginDto traceByOrderAndProduct(Integer orderId, Integer productId) {
                log.info("Truy xuất nguồn gốc sản phẩm bằng đơn hàng ID: {} và sản phẩm ID: {}", orderId, productId);

                // Tìm đơn hàng
                Order order = orderRepository.findById(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy đơn hàng với ID: " + orderId));

                // Tìm sản phẩm trong đơn hàng
                OrderItem orderItem = orderItemRepository.findByOrderIdAndProductId(orderId, productId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy sản phẩm ID: " + productId + " trong đơn hàng ID: "
                                                                + orderId));

                // Lấy thông tin sản phẩm
                Product product = orderItem.getProduct();

                return getProductOriginInfo(product);
        }

        @Override
        @Transactional
        public String generateQrCode(Integer productId) {
                log.info("Tạo mã QR cho sản phẩm ID: {}", productId);

                // Tìm sản phẩm
                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy sản phẩm với ID: " + productId));

                // Tạo mã QR
                String qrCodeUrl = qrCodeGenerator.generateProductQrCode(productId);

                // Cập nhật URL mã QR vào sản phẩm
                product.setQrCode(qrCodeUrl);
                productRepository.save(product);

                // Ghi log
                systemLogService.logInfo("QR_CODE_GENERATED", "Đã tạo mã QR cho sản phẩm: " + product.getName(), null);

                return qrCodeUrl;
        }

        /**
         * Lấy thông tin nguồn gốc của sản phẩm
         * 
         * @param product Sản phẩm cần lấy thông tin
         * @return DTO chứa thông tin nguồn gốc sản phẩm
         */
        private ProductOriginDto getProductOriginInfo(Product product) {
                // Lấy thông tin chi tiết về nguồn gốc
                ProductOrigin origin = productOriginRepository.findByProduct(product)
                                .orElse(null);

                // Lấy thông tin về hành trình sản phẩm
                List<ProductOriginJourney> journeys = productOriginJourneyRepository
                                .findByProductOrderByTimestampAsc(product);

                // Ghi log truy xuất
                systemLogService.logInfo("PRODUCT_ORIGIN_TRACED", "Truy xuất nguồn gốc sản phẩm: " + product.getName(),
                                null);

                // Chuyển đổi sang DTO
                return mapToProductOriginDto(product, origin, journeys);
        }

        /**
         * Chuyển đổi các entities thành DTO
         * 
         * @param product  Sản phẩm
         * @param origin   Thông tin nguồn gốc (có thể null)
         * @param journeys Danh sách các hành trình sản phẩm
         * @return DTO chứa thông tin nguồn gốc sản phẩm
         */
        private ProductOriginDto mapToProductOriginDto(Product product, ProductOrigin origin,
                        List<ProductOriginJourney> journeys) {
                // Lấy URL hình ảnh đầu tiên của sản phẩm nếu có
                String imageUrl = null;
                if (product.getImages() != null && !product.getImages().isEmpty()) {
                        imageUrl = product.getImages().get(0).getImageUrl();
                }

                Farmer farmer = product.getFarmer();
                User user = farmer.getUser();

                ProductOriginDto.ProductOriginDtoBuilder builder = ProductOriginDto.builder()
                                .productId(product.getId())
                                .productName(product.getName())
                                .productCategory(product.getCategory())
                                .imageUrl(imageUrl)
                                .originInfo(product.getOriginInfo())
                                .farmerId(farmer.getId())
                                .farmerName(user.getFullName())
                                .farmName(farmer.getFarmName())
                                .farmAddress(farmer.getFarmAddress())
                                .farmerDescription(farmer.getBio())
                                .farmerImageUrl(user.getImageUrl());

                // Thêm thông tin chi tiết về nguồn gốc nếu có
                if (origin != null) {
                        builder
                                        .farmingArea(origin.getFarmingArea())
                                        .certification(origin.getCertification())
                                        .plantingDate(origin.getPlantingDate())
                                        .harvestDate(origin.getHarvestDate());
                }

                // Chuyển đổi danh sách hành trình
                List<ProductOriginDto.ProductJourneyDto> journeyDtos = journeys.stream()
                                .map(journey -> {
                                        // Phân tách danh sách URL hình ảnh từ chuỗi
                                        List<String> imageUrls = journey.getImages() != null
                                                        ? Stream.of(journey.getImages().split(","))
                                                                        .map(String::trim)
                                                                        .filter(s -> !s.isEmpty())
                                                                        .collect(Collectors.toList())
                                                        : null;

                                        return ProductOriginDto.ProductJourneyDto.builder()
                                                        .stage(journey.getStage())
                                                        .description(journey.getDescription())
                                                        .timestamp(journey.getTimestamp())
                                                        .location(journey.getLocation())
                                                        .imageUrls(imageUrls)
                                                        .build();
                                })
                                .collect(Collectors.toList());

                builder.journey(journeyDtos);

                return builder.build();
        }
}