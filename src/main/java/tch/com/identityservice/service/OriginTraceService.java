package tch.com.identityservice.service;

import org.springframework.stereotype.Service;
import tch.com.identityservice.dto.response.origin.ProductOriginDto;

/**
 * Service interface cho chức năng truy xuất nguồn gốc sản phẩm
 */
@Service
public interface OriginTraceService {

    /**
     * Truy xuất nguồn gốc sản phẩm bằng mã QR
     * 
     * @param qrCode Mã QR của sản phẩm
     * @return Thông tin nguồn gốc sản phẩm
     */
    ProductOriginDto traceByQrCode(String qrCode);

    /**
     * Truy xuất nguồn gốc sản phẩm bằng ID sản phẩm
     * 
     * @param productId ID của sản phẩm
     * @return Thông tin nguồn gốc sản phẩm
     */
    ProductOriginDto traceByProductId(Integer productId);

    /**
     * Truy xuất nguồn gốc sản phẩm bằng ID đơn hàng và ID sản phẩm
     * 
     * @param orderId   ID của đơn hàng
     * @param productId ID của sản phẩm trong đơn hàng
     * @return Thông tin nguồn gốc sản phẩm
     */
    ProductOriginDto traceByOrderAndProduct(Integer orderId, Integer productId);

    /**
     * Tạo mã QR cho sản phẩm
     * 
     * @param productId ID của sản phẩm
     * @return URL đến mã QR đã tạo
     */
    String generateQrCode(Integer productId);
}