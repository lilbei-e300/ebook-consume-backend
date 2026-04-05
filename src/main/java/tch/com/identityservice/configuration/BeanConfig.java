package tch.com.identityservice.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tch.com.identityservice.mapper.UserMapper;
import tch.com.identityservice.mapper.UserMapperManualImpl;

@Configuration
public class BeanConfig {

    @Bean
    public UserMapper userMapper() {
        return new UserMapperManualImpl();
    }
}