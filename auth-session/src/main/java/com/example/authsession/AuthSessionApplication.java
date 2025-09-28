package com.example.authsession;

import com.example.authsession.config.DelayInterceptor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.*;

@SpringBootApplication
public class AuthSessionApplication implements WebMvcConfigurer {

	private final DelayInterceptor delayInterceptor;
	public AuthSessionApplication(DelayInterceptor delayInterceptor) {
		this.delayInterceptor = delayInterceptor;
	}

	public static void main(String[] args) {
		SpringApplication.run(AuthSessionApplication.class, args);
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(delayInterceptor).addPathPatterns("/**");
	}
}
