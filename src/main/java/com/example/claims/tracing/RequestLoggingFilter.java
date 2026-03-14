package com.example.claims.tracing;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

@Slf4j
@Component
@Order(1)
public class RequestLoggingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpRes = (HttpServletResponse) response;

        long start = Instant.now().toEpochMilli();

        try {
            chain.doFilter(request, response);
        } finally {
            long duration = Instant.now().toEpochMilli() - start;
            log.info("{} {} {} {}ms",
                    httpReq.getMethod(),
                    httpReq.getRequestURI(),
                    httpRes.getStatus(),
                    duration);
        }
    }
}
