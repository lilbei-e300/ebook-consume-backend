package tch.com.identityservice.service.implementations;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import tch.com.identityservice.configuration.EbayConfig;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.service.interfaces.MarketplaceIntegrationService;

import java.time.LocalDateTime;
import java.util.*;
import jakarta.annotation.PostConstruct;

@Slf4j
@Service
@RequiredArgsConstructor
public class EbayIntegrationServiceImpl implements MarketplaceIntegrationService {

    private final EbayConfig ebayConfig;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private String authToken;
    private LocalDateTime tokenExpiry;

    @PostConstruct
    public void init() {
        // Kiểm tra cấu hình khi khởi tạo
        log.info("Đang khởi tạo EbayIntegrationService với cấu hình: {}", ebayConfig.getConfigInfo());
        if (!ebayConfig.isValid()) {
            log.error("Cấu hình eBay không hợp lệ. Vui lòng kiểm tra biến môi trường hoặc application.yml");
        }
    }

    @Override
    public boolean postToEbaySandbox(Product product) {
        return postToEbay(product);
    }

    @Override
    public boolean updateOnEbaySandbox(Product product) {
        return updateOnEbay(product);
    }

    @Override
    public boolean deleteFromEbaySandbox(Product product) {
        return deleteFromEbay(product);
    }

    private boolean postToEbay(Product product) {
        try {
            log.info("=== BẮT ĐẦU QUÁ TRÌNH ĐĂNG SẢN PHẨM LÊN EBAY ===");
            log.info("Thông tin sản phẩm: ID={}, Tên={}, Giá={}",
                    product.getId(), product.getName(), product.getPrice());

            // Lấy token xác thực trước
            String token = getAuthToken();
            if (token == null) {
                log.error("Không thể lấy được token xác thực. Hủy quá trình đăng sản phẩm.");
                return false;
            }

            // Tạo headers với thông tin xác thực
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/xml;charset=UTF-8"));
            headers.set("X-EBAY-API-IAF-TOKEN", token);
            headers.set("X-EBAY-API-SITEID", "0"); // 0 là US, thay đổi tùy theo marketplace
            headers.set("X-EBAY-API-COMPATIBILITY-LEVEL", "967");
            headers.set("X-EBAY-API-CALL-NAME", "AddFixedPriceItem");
            headers.set("X-EBAY-API-DETAIL-LEVEL", "0");

            // Tạo request body dạng XML với encoding UTF-8
            String requestBody = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                    "<AddFixedPriceItemRequest xmlns=\"urn:ebay:apis:eBLBaseComponents\">" +
                    "<RequesterCredentials>" +
                    "<eBayAuthToken>" + token + "</eBayAuthToken>" +
                    "</RequesterCredentials>" +
                    "<Item>" +
                    "<Title>" + product.getName() + "</Title>" +
                    "<Description>" + product.getDescription() + "</Description>" +
                    "<PrimaryCategory>" +
                    "<CategoryID>9355</CategoryID>" +
                    "</PrimaryCategory>" +
                    "<StartPrice>" + product.getPrice() + "</StartPrice>" +
                    "<CategoryMappingAllowed>true</CategoryMappingAllowed>" +
                    "<Country>US</Country>" +
                    "<Currency>USD</Currency>" +
                    "<DispatchTimeMax>3</DispatchTimeMax>" +
                    "<ListingDuration>GTC</ListingDuration>" +
                    "<ListingType>FixedPriceItem</ListingType>" +
                    "<Quantity>" + product.getStock() + "</Quantity>" +
                    "<ConditionID>1000</ConditionID>" +
                    "<Location>Ho Chi Minh City, Vietnam</Location>" +
                    "<PictureDetails>" +
                    "<GalleryType>Gallery</GalleryType>" +
                    "<GalleryURL>"
                    + (product.getImages() != null && !product.getImages().isEmpty()
                            ? product.getImages().get(0).getImageUrl()
                            : "")
                    + "</GalleryURL>" +
                    "<PhotoDisplay>PicturePack</PhotoDisplay>" +
                    "</PictureDetails>" +
                    "<ItemSpecifics>" +
                    "<NameValueList>" +
                    "<Name>Brand</Name>" +
                    "<Value>Organic</Value>" +
                    "</NameValueList>" +
                    "<NameValueList>" +
                    "<Name>Color</Name>" +
                    "<Value>Orange</Value>" +
                    "</NameValueList>" +
                    "<NameValueList>" +
                    "<Name>Model</Name>" +
                    "<Value>Fresh</Value>" +
                    "</NameValueList>" +
                    "<NameValueList>" +
                    "<Name>Storage Capacity</Name>" +
                    "<Value>1 kg</Value>" +
                    "</NameValueList>" +
                    "</ItemSpecifics>" +
                    "<ReturnPolicy>" +
                    "<ReturnsAcceptedOption>ReturnsAccepted</ReturnsAcceptedOption>" +
                    "<RefundOption>MoneyBack</RefundOption>" +
                    "<ReturnsWithinOption>Days_30</ReturnsWithinOption>" +
                    "<ShippingCostPaidByOption>Buyer</ShippingCostPaidByOption>" +
                    "</ReturnPolicy>" +
                    "<ShippingDetails>" +
                    "<ShippingType>Flat</ShippingType>" +
                    "<ShippingServiceOptions>" +
                    "<ShippingServicePriority>1</ShippingServicePriority>" +
                    "<ShippingService>USPSMedia</ShippingService>" +
                    "<ShippingServiceCost>0.0</ShippingServiceCost>" +
                    "<ShippingServiceAdditionalCost>0.0</ShippingServiceAdditionalCost>" +
                    "</ShippingServiceOptions>" +
                    "</ShippingDetails>" +
                    "<Site>US</Site>" +
                    "</Item>" +
                    "</AddFixedPriceItemRequest>";

            // Ghi log request đầy đủ để debug
            log.info("Request URL: {}", ebayConfig.getSandboxUrl());
            log.info("Request Headers: {}", headers);
            log.info("Request Body: {}", requestBody);

            // Gọi API eBay
            HttpEntity<String> request = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                    ebayConfig.getSandboxUrl(),
                    HttpMethod.POST,
                    request,
                    String.class);

            String response = responseEntity.getBody();

            // Log response để debug
            log.info("Response status: {}", responseEntity.getStatusCode());
            log.info("Response từ eBay API: {}", response);

            // Kiểm tra response
            if (response != null && response.contains("<Ack>Success</Ack>")) {
                // Lấy ItemID từ response
                int itemIdStart = response.indexOf("<ItemID>") + 8;
                int itemIdEnd = response.indexOf("</ItemID>");
                if (itemIdStart > 8 && itemIdEnd > itemIdStart) {
                    String itemId = response.substring(itemIdStart, itemIdEnd);
                    product.setEbayItemId(itemId);
                    log.info("Đăng sản phẩm thành công với ItemID: {}", itemId);
                }
                log.info("=== HOÀN THÀNH QUÁ TRÌNH ĐĂNG SẢN PHẨM LÊN EBAY ===");
                return true;
            } else {
                log.error("Đăng sản phẩm thất bại. Response: {}", response);
                return false;
            }

        } catch (Exception e) {
            log.error("=== LỖI KHI ĐĂNG SẢN PHẨM LÊN EBAY ===");
            log.error("Chi tiết lỗi: {}", e.getMessage());
            if (e instanceof HttpClientErrorException) {
                HttpClientErrorException ex = (HttpClientErrorException) e;
                log.error("Status code: {}", ex.getStatusCode());
                log.error("Response body: {}", ex.getResponseBodyAsString());
            }
            log.error("Stack trace:", e);
            return false;
        }
    }

    private boolean updateOnEbay(Product product) {
        try {
            log.info("=== BẮT ĐẦU QUÁ TRÌNH CẬP NHẬT SẢN PHẨM TRÊN EBAY ===");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-EBAY-API-IAF-TOKEN", getAuthToken());
            headers.set("X-EBAY-API-SITEID", "0");
            headers.set("X-EBAY-API-COMPATIBILITY-LEVEL", "967");
            headers.set("X-EBAY-API-CALL-NAME", "ReviseFixedPriceItem");

            String requestBody = createUpdateRequest(product);

            HttpEntity<String> request = new HttpEntity<>(requestBody, headers);
            String response = restTemplate.postForObject(ebayConfig.getSandboxUrl(), request, String.class);

            log.info("=== HOÀN THÀNH QUÁ TRÌNH CẬP NHẬT SẢN PHẨM TRÊN EBAY ===");
            return true;

        } catch (Exception e) {
            log.error("=== LỖI KHI CẬP NHẬT SẢN PHẨM TRÊN EBAY ===");
            log.error("Chi tiết lỗi: {}", e.getMessage());
            log.error("Stack trace:", e);
            return false;
        }
    }

    private boolean deleteFromEbay(Product product) {
        try {
            log.info("=== BẮT ĐẦU QUÁ TRÌNH HỦY SẢN PHẨM TRÊN EBAY ===");
            log.info("Thông tin sản phẩm: ID={}, Tên={}, eBay ItemID={}",
                    product.getId(), product.getName(), product.getEbayItemId());

            // Lấy token xác thực
            String token = getAuthToken();
            if (token == null) {
                log.error("Không thể lấy được token xác thực. Hủy quá trình xóa sản phẩm.");
                return false;
            }

            // Tạo headers với thông tin xác thực
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/xml;charset=UTF-8"));
            headers.set("X-EBAY-API-IAF-TOKEN", token);
            headers.set("X-EBAY-API-SITEID", "0");
            headers.set("X-EBAY-API-COMPATIBILITY-LEVEL", "967");
            headers.set("X-EBAY-API-CALL-NAME", "EndFixedPriceItem");
            headers.set("X-EBAY-API-DETAIL-LEVEL", "0");

            // Tạo request body
            String requestBody = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                    "<EndFixedPriceItemRequest xmlns=\"urn:ebay:apis:eBLBaseComponents\">" +
                    "<RequesterCredentials>" +
                    "<eBayAuthToken>" + token + "</eBayAuthToken>" +
                    "</RequesterCredentials>" +
                    "<ItemID>" + product.getEbayItemId() + "</ItemID>" +
                    "<EndingReason>NotAvailable</EndingReason>" +
                    "</EndFixedPriceItemRequest>";

            // Ghi log request để debug
            log.info("Request URL: {}", ebayConfig.getSandboxUrl());
            log.info("Request Headers: {}", headers);
            log.info("Request Body: {}", requestBody);

            // Gọi API eBay
            HttpEntity<String> request = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                    ebayConfig.getSandboxUrl(),
                    HttpMethod.POST,
                    request,
                    String.class);

            String response = responseEntity.getBody();

            // Log response để debug
            log.info("Response status: {}", responseEntity.getStatusCode());
            log.info("Response từ eBay API: {}", response);

            // Kiểm tra response
            if (response != null && response.contains("<Ack>Success</Ack>")) {
                log.info("Hủy sản phẩm thành công trên eBay");
                log.info("=== HOÀN THÀNH QUÁ TRÌNH HỦY SẢN PHẨM TRÊN EBAY ===");
                return true;
            } else {
                log.error("Hủy sản phẩm thất bại. Response: {}", response);
                return false;
            }

        } catch (Exception e) {
            log.error("=== LỖI KHI HỦY SẢN PHẨM TRÊN EBAY ===");
            log.error("Chi tiết lỗi: {}", e.getMessage());
            if (e instanceof HttpClientErrorException) {
                HttpClientErrorException ex = (HttpClientErrorException) e;
                log.error("Status code: {}", ex.getStatusCode());
                log.error("Response body: {}", ex.getResponseBodyAsString());
            }
            log.error("Stack trace:", e);
            return false;
        }
    }

    private String getAuthToken() {
        // Kiểm tra nếu token còn hạn
        if (authToken != null && tokenExpiry != null && LocalDateTime.now().isBefore(tokenExpiry)) {
            log.info("Sử dụng token hiện có, còn hạn đến: {}", tokenExpiry);
            return authToken;
        }

        try {
            // Sử dụng user token trực tiếp
            authToken = ebayConfig.getUserToken();
            // User token thường có hạn 18 tháng
            tokenExpiry = LocalDateTime.now().plusMonths(17); // Đặt hạn sớm hơn 1 tháng để đảm bảo an toàn

            log.info("=== THÔNG TIN USER TOKEN ===");
            log.info("Đã sử dụng user token");
            log.info("Token length: {}", authToken != null ? authToken.length() : 0);
            log.info("Token Expiry: {}", tokenExpiry);
            log.info("=== KẾT THÚC THÔNG TIN USER TOKEN ===");

            return authToken;

        } catch (Exception e) {
            log.error("=== LỖI KHI SỬ DỤNG USER TOKEN ===");
            log.error("Chi tiết lỗi: {}", e.getMessage());
            log.error("Stack trace:", e);
            log.error("=== KẾT THÚC LỖI ===");
            return null;
        }
    }

    private String createListingRequest(Product product) {
        try {
            Map<String, Object> item = new HashMap<>();
            item.put("Title", product.getName());
            item.put("Description", product.getDescription());
            item.put("PrimaryCategory", Map.of("CategoryID", "9355")); // Books category
            item.put("StartPrice", product.getPrice().toString());
            item.put("CategoryMappingAllowed", true);
            item.put("Country", "US");
            item.put("Currency", "USD");
            item.put("DispatchTimeMax", 3);
            item.put("ListingDuration", "Days_7");
            item.put("ListingType", "FixedPriceItem");
            item.put("PaymentMethods", new String[] { "PayPal" });
            item.put("PayPalEmailAddress", "your-paypal@email.com");

            if (!product.getImages().isEmpty()) {
                Map<String, String> pictureDetails = new HashMap<>();
                pictureDetails.put("PictureURL", product.getImages().get(0).getImageUrl());
                item.put("PictureDetails", pictureDetails);
            }

            item.put("Quantity", product.getStock());

            Map<String, String> returnPolicy = new HashMap<>();
            returnPolicy.put("ReturnsAcceptedOption", "ReturnsAccepted");
            returnPolicy.put("RefundOption", "MoneyBack");
            returnPolicy.put("ReturnsWithinOption", "Days_30");
            returnPolicy.put("ShippingCostPaidByOption", "Buyer");
            item.put("ReturnPolicy", returnPolicy);

            Map<String, Object> shippingDetails = new HashMap<>();
            shippingDetails.put("ShippingType", "Flat");

            Map<String, Object> shippingServiceOption = new HashMap<>();
            shippingServiceOption.put("ShippingServicePriority", 1);
            shippingServiceOption.put("ShippingService", "USPSMedia");
            shippingServiceOption.put("ShippingServiceCost", "0.0");

            shippingDetails.put("ShippingServiceOptions", new Object[] { shippingServiceOption });
            item.put("ShippingDetails", shippingDetails);

            item.put("Site", "US");

            Map<String, Object> request = new HashMap<>();
            request.put("Item", item);

            return objectMapper.writeValueAsString(request);
        } catch (Exception e) {
            log.error("Lỗi khi tạo request đăng sản phẩm: {}", e.getMessage());
            throw new RuntimeException("Không thể tạo request đăng sản phẩm", e);
        }
    }

    private String createUpdateRequest(Product product) {
        try {
            Map<String, Object> item = new HashMap<>();
            item.put("ItemID", product.getEbayItemId());
            item.put("Title", product.getName());
            item.put("Description", product.getDescription());
            item.put("StartPrice", product.getPrice().toString());
            item.put("Quantity", product.getStock());

            if (!product.getImages().isEmpty()) {
                Map<String, String> pictureDetails = new HashMap<>();
                pictureDetails.put("PictureURL", product.getImages().get(0).getImageUrl());
                item.put("PictureDetails", pictureDetails);
            }

            Map<String, Object> request = new HashMap<>();
            request.put("Item", item);

            return objectMapper.writeValueAsString(request);
        } catch (Exception e) {
            log.error("Lỗi khi tạo request cập nhật sản phẩm: {}", e.getMessage());
            throw new RuntimeException("Không thể tạo request cập nhật sản phẩm", e);
        }
    }

    private String createDeleteRequest(Product product) {
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("ItemID", product.getEbayItemId());
            request.put("EndingReason", "NotAvailable");

            return objectMapper.writeValueAsString(request);
        } catch (Exception e) {
            log.error("Lỗi khi tạo request xóa sản phẩm: {}", e.getMessage());
            throw new RuntimeException("Không thể tạo request xóa sản phẩm", e);
        }
    }
}