package ci.thischshop.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/** Limite en mémoire, par adresse IP : suffisante pour un seul serveur. */
@Component
@Order(-101)
public class RateLimitFilter extends OncePerRequestFilter {
    private static final long WINDOW_MS = 10 * 60 * 1000;
    private final Map<String, Deque<Long>> hits = new HashMap<>();
    private final int maxOrders;
    private final int maxFailures;

    public RateLimitFilter(@Value("${thisch.limit.orders:10}") int maxOrders,
                           @Value("${thisch.limit.login-failures:10}") int maxFailures) {
        this.maxOrders = maxOrders;
        this.maxFailures = maxFailures;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String ip = request.getRemoteAddr();
        boolean order = "POST".equals(request.getMethod()) && request.getServletPath().startsWith("/api/orders");
        boolean login = request.getHeader("Authorization") != null;
        if ((order && count("o" + ip) >= maxOrders) || (login && count("l" + ip) >= maxFailures)) {
            response.setStatus(429);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":\"TOO_MANY_REQUESTS\",\"message\":\"Trop de tentatives. Réessayez dans quelques minutes.\"}");
            return;
        }
        if (order) add("o" + ip);
        chain.doFilter(request, response);
        if (login && response.getStatus() == 401) add("l" + ip);
    }

    private synchronized int count(String key) {
        Deque<Long> times = hits.get(key);
        if (times == null) return 0;
        long limit = System.currentTimeMillis() - WINDOW_MS;
        while (!times.isEmpty() && times.peekFirst() < limit) times.pollFirst();
        if (times.isEmpty()) hits.remove(key);
        return times.size();
    }

    private synchronized void add(String key) {
        hits.computeIfAbsent(key, k -> new ArrayDeque<>()).addLast(System.currentTimeMillis());
    }
}
