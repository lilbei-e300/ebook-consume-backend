package tch.com.identityservice.service.implementations;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.service.interfaces.QRCodeService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Slf4j
public class QRCodeServiceImpl implements QRCodeService {

    private static final int QR_CODE_SIZE = 300;
    private static final String QR_CODE_FORMAT = "PNG";

    @Override
    @Transactional(readOnly = true)
    public String generateOrderQRCode(Order order) {
        try {
            String content = createOrderQRContent(order);
            return generateQRCode(content);
        } catch (WriterException | IOException e) {
            log.error("Lỗi khi tạo mã QR cho đơn hàng: {}", order.getId(), e);
            throw new RuntimeException("Không thể tạo mã QR cho đơn hàng", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public String generateProductQRCode(Product product) {
        try {
            String content = createProductQRContent(product);
            return generateQRCode(content);
        } catch (WriterException | IOException e) {
            log.error("Lỗi khi tạo mã QR cho sản phẩm: {}", product.getId(), e);
            throw new RuntimeException("Không thể tạo mã QR cho sản phẩm", e);
        }
    }

    private String generateQRCode(String content) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, QR_CODE_SIZE, QR_CODE_SIZE);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, QR_CODE_FORMAT, outputStream);
        byte[] qrCodeBytes = outputStream.toByteArray();

        return Base64.getEncoder().encodeToString(qrCodeBytes);
    }

    private String createOrderQRContent(Order order) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        StringBuilder content = new StringBuilder();

        content.append("Mã đơn hàng: ").append(order.getOrderCode()).append("\n");
        content.append("Ngày tạo: ").append(order.getCreatedAt().format(formatter)).append("\n");
        content.append("Nông dân: ").append(order.getFarmer().getUser().getFullName()).append("\n");
        content.append("Nông trại: ").append(order.getFarmer().getFarmName()).append("\n");
        content.append("Địa chỉ nông trại: ").append(order.getFarmer().getFarmAddress()).append("\n\n");

        content.append("Danh sách sản phẩm:\n");
        order.getItems().forEach(item -> {
            content.append("- ").append(item.getProduct().getName())
                    .append(" (SL: ").append(item.getQuantity())
                    .append(", Nguồn gốc: ").append(item.getProduct().getOriginInfo())
                    .append(")\n");
        });

        return content.toString();
    }

    private String createProductQRContent(Product product) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        StringBuilder content = new StringBuilder();

        content.append("THÔNG TIN SẢN PHẨM\n");
        content.append("-------------------\n");
        content.append("Tên sản phẩm: ").append(product.getName()).append("\n");
        content.append("Mô tả: ").append(product.getDescription()).append("\n");
        content.append("Giá: ").append(product.getPrice()).append(" VNĐ\n");
        content.append("Danh mục: ").append(product.getCategory()).append("\n\n");

        content.append("THÔNG TIN NGUỒN GỐC\n");
        content.append("-------------------\n");
        content.append("Nguồn gốc: ").append(product.getOriginInfo()).append("\n");
        content.append("Quy trình sản xuất: ").append(product.getProductionProcess()).append("\n");
        content.append("Chứng nhận: ").append(product.getCertification()).append("\n\n");

        content.append("THÔNG TIN NÔNG DÂN\n");
        content.append("-------------------\n");
        content.append("Tên nông dân: ").append(product.getFarmer().getUser().getFullName()).append("\n");
        content.append("Nông trại: ").append(product.getFarmer().getFarmName()).append("\n");
        content.append("Địa chỉ: ").append(product.getFarmer().getFarmAddress()).append("\n\n");

        content.append("THÔNG TIN KHÁC\n");
        content.append("-------------------\n");
        content.append("Ngày tạo: ").append(product.getCreatedAt().format(formatter)).append("\n");
        content.append("Cập nhật lần cuối: ").append(product.getUpdatedAt().format(formatter)).append("\n");

        return content.toString();
    }
}