package tch.com.identityservice.configuration;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "tch.com.identityservice.mapper")
public class MapperConfig {
}