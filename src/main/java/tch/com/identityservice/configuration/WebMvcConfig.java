package tch.com.identityservice.configuration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@Slf4j
public class WebMvcConfig implements WebMvcConfigurer {

  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    log.info("Configuring custom resource handlers");

    // Đăng ký handler xử lý tài nguyên tĩnh đường dẫn /static/**
    registry
        .addResourceHandler("/static/**")
        .addResourceLocations("classpath:/static/")
        .setCachePeriod(3600);

    // Đăng ký handler xử lý tài nguyên tĩnh đường dẫn /files/**
    registry
        .addResourceHandler("/files/**")
        .addResourceLocations("file:files/")
        .setCachePeriod(3600);

    log.info("Resource handlers configured: static content and files");
  }

  @Override
  public void configurePathMatch(PathMatchConfigurer configurer) {
    log.info("Configuring path matching");

    // Đảm bảo các đường dẫn được xử lý chính xác
    configurer
        .setUseSuffixPatternMatch(
            false) // Không sử dụng suffix pattern matching (.html, .json, etc.)
        .setUseTrailingSlashMatch(
            true); // URL với / ở cuối được xem là khớp với controller tương ứng

    log.info(
        "Path matching configured: suffix pattern matching disabled, trailing slash matching enabled");
  }

  @Override
  public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
    log.info("Configuring content negotiation");

    // Cấu hình content negotiation
    configurer
        .favorParameter(false)
        .ignoreAcceptHeader(false)
        .defaultContentType(MediaType.APPLICATION_JSON)
        .mediaType("json", MediaType.APPLICATION_JSON)
        .mediaType("multipart", MediaType.MULTIPART_FORM_DATA);

    log.info("Content negotiation configured: default to JSON, added multipart support");
  }
}
