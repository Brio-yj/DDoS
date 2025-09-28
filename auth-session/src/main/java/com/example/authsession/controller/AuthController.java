package com.example.authsession.controller;

import com.example.authsession.dto.ApiResponse;
import com.example.authsession.dto.LoginRequest;
import com.example.authsession.domain.User;
import com.example.authsession.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    public static final String SESSION_USER_KEY = "USER_ID";

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@RequestBody LoginRequest req, HttpServletRequest servletRequest) {
        log.info("POST /auth/login 요청 받음 - username={}", req.getUsername());
        Optional<User> found = userService.findByUsername(req.getUsername());
        if (found.isEmpty()) {
            log.warn("로그인 실패: 사용자 없음 - username={}", req.getUsername());
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Invalid credentials", null));
        }
        User user = found.get();
        if (!user.getPassword().equals(req.getPassword())) {
            log.warn("로그인 실패: 비밀번호 불일치 - username={}", req.getUsername());
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Invalid credentials", null));
        }

        HttpSession session = servletRequest.getSession(true);
        session.setAttribute(SESSION_USER_KEY, user.getId());

        log.info("로그인 성공 - username={}, userId={}, sessionId={}", user.getUsername(), user.getId(), session.getId());
        return ResponseEntity.ok(new ApiResponse<>(true, "Logged in", Map.of(
                "userId", user.getId(),
                "username", user.getUsername()
        )));
    }

    @GetMapping("/whoami")
    public ResponseEntity<ApiResponse<Map<String, Object>>> whoami(HttpServletRequest req) {
        log.info("GET /auth/whoami 요청 받음 - cookies={}", req.getHeader("Cookie"));
        HttpSession session = req.getSession(false);
        if (session == null) {
            log.warn("whoami 인증 실패: 세션 없음");
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Not authenticated", null));
        }
        Object uid = session.getAttribute(SESSION_USER_KEY);
        if (uid == null) {
            log.warn("whoami 인증 실패: 세션에 사용자 ID 없음 - sessionId={}", session.getId());
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Not authenticated", null));
        }
        Long userId = (Long) uid;
        Optional<User> userOpt = userService.findById(userId);
        if (userOpt.isEmpty()) {
            log.error("whoami: 세션에 저장된 사용자(id={})를 DB에서 찾을 수 없음", userId);
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "User not found", null));
        }
        User u = userOpt.get();
        log.info("whoami 성공 - userId={}, username={}", u.getId(), u.getUsername());
        return ResponseEntity.ok(new ApiResponse<>(true, "OK", Map.of(
                "id", u.getId(),
                "username", u.getUsername()
        )));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Object>> logout(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            log.info("POST /auth/logout - invalidate sessionId={}", session.getId());
            session.invalidate();
        } else {
            log.info("POST /auth/logout - 세션이 없음");
        }
        return ResponseEntity.ok(new ApiResponse<>(true, "Logged out", null));
    }
}
