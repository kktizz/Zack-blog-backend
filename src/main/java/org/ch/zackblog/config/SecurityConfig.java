package org.ch.zackblog.config;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.ch.zackblog.security.JwtAuthenticationFilter;
import org.ch.zackblog.security.JwtUtil;
import org.ch.zackblog.security.SecurityErrorWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtUtil jwtUtil,
            SecurityErrorWriter securityErrorWriter)
            throws Exception {
        http.
                csrf(csrf -> csrf.disable())
                //设置无状态会话
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                //配置访问权限
                .authorizeHttpRequests(auth -> auth

                        //错误处理接口
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        //注册接口
                        .requestMatchers("/api/user/register").permitAll()
                        //登录接口
                        .requestMatchers("/api/user/login").permitAll()

                        //游客可以访问的接口
                        .requestMatchers(HttpMethod.GET,
                                "/api/blog",
                                "/api/blog/detail/*").permitAll()
                        .requestMatchers(
                                HttpMethod.GET,
                                "/uploads/**").permitAll()
                        .requestMatchers(
                                HttpMethod.HEAD,
                                "/uploads/**").permitAll()

                        //其他接口都需要登录
                        .anyRequest().authenticated()
                )
                //配置异常处理
                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint((request, response, ex) ->
                                securityErrorWriter.write(
                                        response,
                                        HttpServletResponse.SC_UNAUTHORIZED,//401
                                        "未登录,请先登录"
                                )
                        )
                        .accessDeniedHandler((request, response, ex) ->
                                securityErrorWriter.write(
                                        response,
                                        HttpServletResponse.SC_FORBIDDEN,//403
                                        "权限不足,请联系管理员"
                                )
                        )



                )
                //配置JWT过滤器
                .addFilterBefore(
                        new JwtAuthenticationFilter(
                                jwtUtil, securityErrorWriter),
                        UsernamePasswordAuthenticationFilter.class);



        return http.build();
    }
}
