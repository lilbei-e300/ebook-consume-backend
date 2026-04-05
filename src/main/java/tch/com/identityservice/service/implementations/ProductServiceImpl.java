package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.response.ProductDetailResponse;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.exception.ResourceNotFoundException;
import tch.com.identityservice.repository.ProductRepository;
import tch.com.identityservice.service.interfaces.ProductService;
import tch.com.identityservice.service.interfaces.QRCodeService;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final QRCodeService qrCodeService;

    @Override
    @Transactional(readOnly = true)
    public ProductDetailResponse getProductDetail(Integer productId) {
        log.info("Lấy thông tin chi tiết sản phẩm: {}", productId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + productId));

        return ProductDetailResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .originInfo(product.getOriginInfo())
                .productionProcess(product.getProductionProcess())
                .certification(product.getCertification())
                .images(product.getImages().stream()
                        .map(image -> image.getImageUrl())
                        .collect(Collectors.toList()))
                .farmerName(product.getFarmer().getUser().getFullName())
                .farmName(product.getFarmer().getFarmName())
                .farmAddress(product.getFarmer().getFarmAddress())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public String generateProductQRCode(Integer productId) {
        log.info("Tạo mã QR cho sản phẩm: {}", productId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + productId));

        return qrCodeService.generateProductQRCode(product);
    }
}