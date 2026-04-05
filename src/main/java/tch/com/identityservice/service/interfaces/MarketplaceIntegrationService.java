package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.entity.Product;

public interface MarketplaceIntegrationService {
    /**
     * Đăng sản phẩm lên eBay
     * 
     * @param product Sản phẩm cần đăng
     * @return true nếu đăng thành công, false nếu thất bại
     */
    boolean postToEbaySandbox(Product product);

    /**
     * Cập nhật thông tin sản phẩm trên eBay
     * 
     * @param product Sản phẩm cần cập nhật
     * @return true nếu cập nhật thành công, false nếu thất bại
     */
    boolean updateOnEbaySandbox(Product product);

    /**
     * Xóa sản phẩm khỏi eBay
     * 
     * @param product Sản phẩm cần xóa
     * @return true nếu xóa thành công, false nếu thất bại
     */
    boolean deleteFromEbaySandbox(Product product);
}