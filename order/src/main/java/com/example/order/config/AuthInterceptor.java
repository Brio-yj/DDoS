package com.example.order.config;

import com.example.order.service.JwtService;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.*;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuthInterceptor.class);

    private final JwtService jwtService;
    private final RestTemplate rt;
    private final String authSessionBaseUrl;

    public static final String ATTR_USER_ID = "X_USER_ID";

    public AuthInterceptor(JwtService jwtService, RestTemplate rt,
                           @Value("${auth.session.baseUrl}") String authSessionBaseUrl) {
        this.jwtService = jwtService;
        this.rt = rt;
        this.authSessionBaseUrl = authSessionBaseUrl;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
        log.info("AuthInterceptor: 요청 검사 - method={} uri={} headers={}", req.getMethod(), req.getRequestURI(), req.getHeader("Authorization") != null ? "Bearer present" : "no Authorization");
        // 1) JWT 우선
        String authz = req.getHeader("Authorization");
        if (authz != null && authz.startsWith("Bearer ")) {
            String token = authz.substring("Bearer ".length()).trim();
            try {
                Long uid = jwtService.parseAndGetUserId(token);
                req.setAttribute(ATTR_USER_ID, uid);
                log.info("AuthInterceptor: JWT 인증 성공 - uid={}", uid);
                return true;
            } catch (Exception e) {
                log.warn("AuthInterceptor: JWT 검증 실패 - reason={}", e.getMessage(), e);
                res.setStatus(401);
                return false;
            }
        }

        // 2) JSESSIONID 쿠키로 auth-session /whoami 프록시 검증
        String cookieHeader = req.getHeader("Cookie");
        if (cookieHeader != null && cookieHeader.contains("JSESSIONID")) {
            try {
                log.info("AuthInterceptor: JSESSIONID로 auth-session 검사 - calling {}/auth/whoami", authSessionBaseUrl);
                HttpHeaders headers = new HttpHeaders();
                headers.add(HttpHeaders.COOKIE, cookieHeader);
                HttpEntity<Void> entity = new HttpEntity<>(headers);
                ResponseEntity<Map> r = rt.exchange(
                        authSessionBaseUrl + "/auth/whoami", HttpMethod.GET, entity, Map.class);
                log.info("AuthInterceptor: auth-session 응답 status={}", r.getStatusCode());
                if (r.getStatusCode().is2xxSuccessful() && r.getBody() != null) {
                    Map body = (Map) r.getBody().get("data");
                    Number idNum = (Number) body.get("id");
                    req.setAttribute(ATTR_USER_ID, idNum.longValue());
                    log.info("AuthInterceptor: 세션 인증 성공 - uid={}", idNum.longValue());
                    return true;
                }
            } catch (Exception e) {
                log.warn("AuthInterceptor: auth-session 호출 실패 - reason={}", e.getMessage(), e);
            }
        }

        log.warn("AuthInterceptor: 인증 실패 - 요청 차단");
        res.setStatus(401);
        return false;
    }
}
