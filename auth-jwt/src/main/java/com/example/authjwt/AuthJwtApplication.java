package com.example.authjwt;

import com.example.authjwt.config.DelayInterceptor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.servlet.config.annotation.*;

@SpringBootApplication
public class AuthJwtApplication implements WebMvcConfigurer {

    private final DelayInterceptor delayInterceptor;
    public AuthJwtApplication(DelayInterceptor delayInterceptor) {
        this.delayInterceptor = delayInterceptor;
    }

    public static void main(String[] args) {
        SpringApplication.run(AuthJwtApplication.class, args);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(delayInterceptor).addPathPatterns("/**");
    }
}
