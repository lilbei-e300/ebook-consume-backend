package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.Product;

public interface QRCodeService {
    /**
     * Tạo mã QR cho đơn hàng
     * 
     * @param order Đơn hàng cần tạo mã QR
     * @return Chuỗi Base64 của hình ảnh mã QR
     */
    String generateOrderQRCode(Order order);

    /**
     * Tạo mã QR cho sản phẩm
     */
    String generateProductQRCode(Product product);
}