package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.dto.response.ProductDetailResponse;
import tch.com.identityservice.entity.Product;

public interface ProductService {
    /**
     * Lấy thông tin chi tiết sản phẩm
     * 
     * @param productId ID của sản phẩm
     * @return Thông tin chi tiết sản phẩm
     */
    ProductDetailResponse getProductDetail(Integer productId);

    /**
     * Tạo mã QR cho sản phẩm
     * 
     * @param productId ID của sản phẩm
     * @return Mã QR dưới dạng base64
     */
    String generateProductQRCode(Integer productId);
}