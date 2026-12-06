package ar.edu.utn.frba.ddsi.common.ratelimit;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitProperties props;
    private final AntPathMatcher matcher = new AntPathMatcher();
    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(10))
            .maximumSize(100_000)
            .build();

    public RateLimitFilter(RateLimitProperties props) {
        this.props = props;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req){
        String uri = req.getRequestURI();
        return !props.isEnabled()
                || props.getExcluidas().stream().anyMatch(p -> matcher.match(p, uri));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        RateLimitProperties.Regla regla = reglaPara(req);
        String clave = req.getRemoteAddr() + "|" + regla.getNombre();
        Bucket bucket = buckets.get(clave, k -> crearBucket(regla));
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        if (probe.isConsumed()) {
            res.setHeader("X-RateLimit-Remaining", String.valueOf(probe.getRemainingTokens()));
            chain.doFilter(req,res);
            return;
        }
        long segundos = TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill()) + 1;
        res.setStatus(429);
        res.setHeader("Retry-After", String.valueOf(segundos));
        res.setContentType("application/json");
        res.getWriter().write("{\"error\":\"Demasiadas solicitudes\",\"reintentarEnSegundos\":" + segundos + "}");
    }

    private RateLimitProperties.Regla reglaPara(HttpServletRequest req) {
        return props.getReglas().stream()
                .filter(r -> r.getMetodo() == null || r.getMetodo().equalsIgnoreCase(req.getMethod()))
                .filter(r -> matcher.match(r.getPatron(), req.getRequestURI()))
                .findFirst()
                .orElse(props.getPorDefecto());
    }

    private Bucket crearBucket(RateLimitProperties.Regla r){
        return Bucket.builder()
                .addLimit(l -> l.capacity(r.getCapacidad()).refillGreedy(r.getCapacidad(), r.getPeriodo()))
                .build();
    }

}
