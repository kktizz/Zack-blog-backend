package org.ch.zackblog.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final  JwtUtil jwtUtil;
    private final SecurityErrorWriter securityErrorWriter;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws IOException, ServletException {

        // 1. 获取请求头
        String header = request.getHeader("Authorization");
        //2.判断是否携带Token
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                // 3. 验证Token并获取用户ID
                Long userId = jwtUtil.getUserId(token);

                //4.创建认证对象
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userId,
                                null,
                                List.of()
                        );
                //5.将认证对象存入SecurityContext
                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

            } catch (JwtException | IllegalArgumentException e) {
                //6.如果Token无效，清空SecurityContext
                SecurityContextHolder.clearContext();

                securityErrorWriter.write(
                        response,
                        HttpServletResponse.SC_UNAUTHORIZED,//401
                        "Token无效"
                );
                return;
            }

        }
        //7.继续过滤器链
        filterChain.doFilter(request, response);
    }
}
