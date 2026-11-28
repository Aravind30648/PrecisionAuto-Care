package com.precisionautocare.booking.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class FeignClientInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();

            String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (authHeader != null && !authHeader.isBlank()) {
                template.header(HttpHeaders.AUTHORIZATION, authHeader);
            }

            String userHeader = request.getHeader("X-Auth-User");
            if (userHeader != null && !userHeader.isBlank()) {
                template.header("X-Auth-User", userHeader);
            }

            String roleHeader = request.getHeader("X-Auth-Role");
            if (roleHeader != null && !roleHeader.isBlank()) {
                template.header("X-Auth-Role", roleHeader);
            }
        }
    }
}
