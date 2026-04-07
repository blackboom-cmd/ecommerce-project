package com.example.ecommerce.filter;

import com.example.ecommerce.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    private static final String AUTH_HEADER = "Authorization";
    private static final String TOKEN_PREFIX = "Bearer ";

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        String requestURI = request.getRequestURI();

        // 放行登录、注册等不需要认证的接口
        if (requestURI.contains("/auth/login") || requestURI.contains("/auth/register")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 获取token
        String token = getTokenFromRequest(request);

        if (StringUtils.isNotBlank(token)) {
            // 验证token
            if (jwtUtil.validateToken(token)) {
                Claims claims = jwtUtil.parseToken(token);
                if (claims != null) {
                    Long userId = jwtUtil.getUserIdFromToken(token);
                    String username = jwtUtil.getUsernameFromToken(token);
                    String role = jwtUtil.getRoleFromToken(token);

                    // 创建认证信息
                    List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                    if (StringUtils.isNotBlank(role)) {
                        authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
                    }

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userId, null, authorities);
                    authentication.setDetails(username);

                    // 设置到SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    // 设置request attribute供Controller使用
                    request.setAttribute("userId", userId);
                    request.setAttribute("userRole", role);
                }
            } else {
                // token无效，返回401
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"token无效或已过期\"}");
                return;
            }
        } else {
            // 无token，对于需要认证的接口返回401
            if (!isPublicEndpoint(requestURI)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"未提供token\"}");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头获取token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader(AUTH_HEADER);
        if (StringUtils.isNotBlank(authHeader) && authHeader.startsWith(TOKEN_PREFIX)) {
            return authHeader.substring(TOKEN_PREFIX.length());
        }
        return null;
    }

    /**
     * 判断是否为公开接口（不需要认证）
     */
    private boolean isPublicEndpoint(String uri) {
        // 公开接口列表
        return uri.contains("/auth/login") ||
               uri.contains("/auth/register") ||
               uri.contains("/products/page") || // 商品分页查询
               uri.contains("/products/") || // 商品详情等
               uri.contains("/categories"); // 分类列表
    }
}