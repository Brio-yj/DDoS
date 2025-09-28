package com.example.authsession.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class DelayInterceptor implements HandlerInterceptor {

    // 실행 시 --demo.delay.ms=1000 같이 주면 전역 지연 (ms)
    @Value("${demo.delay.ms:0}")
    private long delayMs;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (delayMs > 0) {
            try { Thread.sleep(delayMs); } catch (InterruptedException ignored) {}
        }
        return true;
    }
}
