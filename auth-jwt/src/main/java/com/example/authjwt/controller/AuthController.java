package com.example.authjwt.controller;

import com.example.authjwt.domain.User;
import com.example.authjwt.dto.ApiResponse;
import com.example.authjwt.dto.LoginRequest;
import com.example.authjwt.service.JwtService;
import com.example.authjwt.service.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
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
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@RequestBody LoginRequest req) {
        log.info("POST /auth/login 요청 - username={}", req.getUsername());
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

        String token = jwtService.issueToken(user.getId(), user.getUsername());
        log.info("로그인 성공 - username={}, userId={}, tokenIssued", user.getUsername(), user.getId());
        return ResponseEntity.ok(new ApiResponse<>(true, "Logged in", Map.of("token", token)));
    }

    @GetMapping("/whoami")
    public ResponseEntity<ApiResponse<Map<String, Object>>> whoami(@RequestHeader(value = "Authorization", required = false) String authz) {
        log.info("GET /auth/whoami 요청 - Authorization header present={}", authz != null);
        if (authz == null || !authz.startsWith("Bearer ")) {
            log.warn("whoami 실패: Bearer 토큰 없음");
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Missing Bearer token", null));
        }
        String token = authz.substring("Bearer ".length()).trim();
        try {
            Jws<Claims> jws = jwtService.parse(token);
            Claims claims = jws.getBody();
            Object uidObj = claims.get("uid");
            Long uid = (uidObj instanceof Integer) ? ((Integer) uidObj).longValue() : (Long) uidObj;

            Optional<User> userOpt = userService.findById(uid);
            if (userOpt.isEmpty()) {
                log.warn("whoami 실패: 토큰의 uid로 사용자 없음 - uid={}", uid);
                return ResponseEntity.status(401).body(new ApiResponse<>(false, "User not found", null));
            }
            User u = userOpt.get();
            log.info("whoami 성공 - uid={}, username={}", uid, u.getUsername());
            return ResponseEntity.ok(new ApiResponse<>(true, "OK", Map.of(
                    "id", u.getId(),
                    "username", u.getUsername(),
                    "exp", claims.getExpiration().getTime()
            )));
        } catch (JwtException e) {
            log.warn("whoami: 토큰 검증 실패 - reason={}", e.getMessage(), e);
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Invalid token", Map.of("reason", e.getMessage())));
        } catch (ClassCastException e) {
            log.error("whoami: claim 타입 변환 문제", e);
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Token claim type error", null));
        }
    }
}
