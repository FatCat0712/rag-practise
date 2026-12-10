package com.eddie.research.ai_research.security;

import com.eddie.research.ai_research.common.ApiError;
import com.eddie.research.ai_research.common.ApiResponse;
import com.eddie.research.ai_research.common.ErrorCode;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticatedPrincipal;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import javax.swing.text.html.Option;
import java.io.IOException;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {
    private final ObjectMapper objectMapper;
    private static final String API_PREFIX = "/api/v1";

    private final ConcurrentHashMap<String, Bucket> buket = new ConcurrentHashMap<>();
    private final AntPathMatcher pathMatcher = new AntPathMatcher();


    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        Limit limit = resolveLimit(request);

        if (limit == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String key = limit.category + ":" + resolveKey(request);
        Bucket bucket = buket.computeIfAbsent(key,
                ignored -> newBucket(limit.capacity(), limit.duration())
        );

        if(!bucket.tryConsume(1)) {
            writeRateLimited(response);
            return;
        }
        filterChain.doFilter(request, response);


    }

    private void writeRateLimited(HttpServletResponse response) throws IOException {
        response.setStatus(ErrorCode.RATE_LIMITED.status().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ApiError error = ApiError.of(ErrorCode.RATE_LIMITED, "Too many requests");

        response.getWriter()
                .write(
                        objectMapper.writeValueAsString(
                                ApiResponse.error(error, UUID.randomUUID().toString())
                        )
                );


    }

    private Bucket newBucket(int capacity, Duration duration) {
        Bandwidth limit = Bandwidth.classic(
                capacity,
                Refill.intervally(capacity, duration)
        );
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    private record Limit(
            String category,
            int capacity,
            Duration duration
    ) {

    }

    private Limit resolveLimit(HttpServletRequest request) {
        String path = request.getRequestURI();
        String method = request.getMethod();
        if(matches(path, method, HttpMethod.POST, API_PREFIX + "/auth/login")) {
            return new Limit("login", 5, Duration.ofMinutes(1));
        }

        if(matches(path, method, HttpMethod.POST, API_PREFIX + "/auth/register")) {
            return new Limit("register", 3, Duration.ofMinutes(1));
        }

        if(path.startsWith(API_PREFIX)) {
            return new Limit("general", 120, Duration.ofMinutes(1));
        }

        return null;
    }

    private boolean matches(String actualPath, String actualMethod, HttpMethod method, String pattern) {
        return pathMatcher.match(pattern, actualPath) && actualMethod.equalsIgnoreCase(method.name());
    }

    private String resolveKey(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if(header != null && header.startsWith("Bearer ")) {
            Optional<AuthPrincipal> principal = jwtService.parse(header.substring(7));
            if(principal.isPresent()) {
                return "user:" + principal.get().userId();
            }
        }
        return "ip:" + clientIp(request);
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("x-forwarded-for");
        if(forwarded != null && !forwarded.isEmpty()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
