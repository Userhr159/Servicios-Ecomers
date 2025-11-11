package com.carlos.pe.api_gateway.config;

import com.carlos.pe.api_gateway.repository.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;


@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtService jwtService;
    private final SecurityProperties securityProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        String method = request.getMethod() != null ? request.getMethod().name() : "UNKNOWN";

        log.info("🛡️ [GATEWAY] Petición entrante -> {} {}", method, path);

        // ✅ 1. Permitir rutas públicas
        if (securityProperties.getPublicPaths().stream()
                .anyMatch(p -> pathMatcher.match(p, path))) {
            log.info("🔓 Ruta pública permitida: {}", path);
            return chain.filter(exchange);
        }

        // ✅ 2. Verificar header Authorization
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("⛔ Petición sin token o formato inválido en {}", path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);

        // ✅ 3. Validar token
        if (!jwtService.validateToken(token)) {
            log.warn("❌ Token inválido o expirado para {}", path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String username = jwtService.extractUsername(token);
        String rol = jwtService.extractRole(token);

        log.info("👤 Usuario autenticado: {} (Rol: {})", username, rol);

        // ✅ 4. Verificar roles según las reglas
        boolean autorizado = securityProperties.getRoleRules().stream()
                .filter(rule -> pathMatcher.match(rule.getPath(), path))
                .filter(rule -> rule.getMethods() == null || rule.getMethods().isEmpty()
                        || rule.getMethods().contains(method))
                .anyMatch(rule -> rule.getRoles().stream()
                        .anyMatch(r -> r.equalsIgnoreCase(rol)));

        if (!autorizado) {
            log.warn("🚫 Acceso denegado -> Usuario: {}, Rol: {}, Método: {}, Ruta: {}", username, rol, method, path);
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
            return exchange.getResponse().setComplete();
        }

        log.info("✅ Acceso permitido -> Usuario: {}, Rol: {}, Método: {}, Ruta: {}", username, rol, method, path);

        // ✅ 5. Añadir headers con información del usuario al request
        ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-User-Name", username)
                .header("X-User-Role", rol)
                .build();

        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    @Override
    public int getOrder() {
        return -1;
    }
}