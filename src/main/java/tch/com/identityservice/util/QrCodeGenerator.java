package tch.com.identityservice.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tch.com.identityservice.service.interfaces.FileStorageService;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Utility class để tạo và lưu mã QR
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class QrCodeGenerator {

    private final FileStorageService fileStorageService;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    /**
     * Tạo mã QR cho sản phẩm
     * 
     * @param productId ID của sản phẩm
     * @return URL đến hình ảnh mã QR đã tạo
     */
    public String generateProductQrCode(Integer productId) {
        String traceUrl = frontendUrl + "/trace/product/" + productId;
        return generateQrCode(traceUrl, "product_" + productId);
    }

    /**
     * Tạo mã QR cho đơn hàng
     * 
     * @param orderId ID của đơn hàng
     * @return URL đến hình ảnh mã QR đã tạo
     */
    public String generateOrderQrCode(Integer orderId) {
        String traceUrl = frontendUrl + "/trace/order/" + orderId;
        return generateQrCode(traceUrl, "order_" + orderId);
    }

    /**
     * Tạo mã QR với nội dung và tên tệp được chỉ định
     * 
     * @param content        Nội dung để mã hóa trong mã QR
     * @param fileNamePrefix Tiền tố cho tên tệp
     * @return URL đến hình ảnh mã QR đã tạo
     */
    private String generateQrCode(String content, String fileNamePrefix) {
        try {
            // Cấu hình mã QR
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.MARGIN, 2);

            // Tạo mã QR
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, 250, 250, hints);

            // Chuyển đổi thành BufferedImage
            BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(bitMatrix);

            // Chuyển đổi thành byte array
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(qrImage, "PNG", baos);
            byte[] imageBytes = baos.toByteArray();

            // Lưu vào hệ thống lưu trữ
            String fileName = fileNamePrefix + "_qr_" + UUID.randomUUID().toString() + ".png";
            return fileStorageService.storeFile(imageBytes, fileName, "image/png");

        } catch (WriterException | IOException e) {
            log.error("Lỗi khi tạo mã QR: {}", e.getMessage());
            throw new RuntimeException("Không thể tạo mã QR", e);
        }
    }
}