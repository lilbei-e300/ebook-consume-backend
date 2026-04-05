package tch.com.identityservice.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import jakarta.annotation.PostConstruct;

@Data
@Configuration
@ConfigurationProperties(prefix = "marketplace.ebay")
public class EbayConfig {
    private String appId;
    private String certId;
    private String devId;
    private String sandboxUrl;
    private String oauthUrl;
    @Value("${marketplace.ebay.ru-name}")
    private String ruName;

    private String userToken;

    @PostConstruct
    public void init() {
        try {
            // Đọc token từ file
            userToken = Files.readString(Paths.get("ebay-token.txt")).trim();
        } catch (IOException e) {
            throw new RuntimeException("Không thể đọc eBay token từ file", e);
        }
    }

    // Hàm kiểm tra cấu hình
    public boolean isValid() {
        return appId != null && !appId.isEmpty() &&
                certId != null && !certId.isEmpty() &&
                devId != null && !devId.isEmpty() &&
                sandboxUrl != null && !sandboxUrl.isEmpty() &&
                oauthUrl != null && !oauthUrl.isEmpty() &&
                userToken != null && !userToken.isEmpty();
    }

    // In ra thông tin cấu hình để debug
    public String getConfigInfo() {
        return "EbayConfig{" +
                "appId='" + appId + '\'' +
                ", certId='" + certId + '\'' +
                ", devId='" + devId + '\'' +
                ", sandboxUrl='" + sandboxUrl + '\'' +
                ", oauthUrl='" + oauthUrl + '\'' +
                ", ruName='" + ruName + '\'' +
                '}';
    }

    public String getUserToken() {
        return userToken;
    }
}