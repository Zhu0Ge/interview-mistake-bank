package com.example.bank.config.interceptor;

import com.example.bank.common.JwtUtil;
import com.example.bank.common.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import lombok.extern.slf4j.Slf4j;

/**
 * JWT 登录拦截器：校验 token 并把用户信息写入 ThreadLocal
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 放行 CORS 预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = request.getHeader("Authorization");
        // 游客模式，没有token直接放行
        if (token == null || !token.startsWith("Bearer ")) {
            return true;
        }
        try {
            Claims claims = jwtUtil.parseToken(token.substring(7));
            Long userId = Long.valueOf(claims.getSubject());
            String username = claims.get("username", String.class);
            UserContext.set(userId, username);
            return true;
        } catch (Exception e) {
            log.warn("解析token失败,按游客处理:{}",e.getMessage());
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 请求结束清理 ThreadLocal，防止线程复用导致的数据串扰
        UserContext.clear();
    }
}
