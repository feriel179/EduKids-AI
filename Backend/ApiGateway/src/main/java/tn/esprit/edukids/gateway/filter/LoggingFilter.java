package tn.esprit.edukids.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Filtre global : trace chaque requete qui traverse la gateway
 * (methode, chemin, code retour, duree).
 */
@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long debut = System.currentTimeMillis();
        String methode = exchange.getRequest().getMethod().name();
        String chemin = exchange.getRequest().getURI().getPath();

        return chain.filter(exchange).doFinally(signal -> log.info("{} {} -> {} ({} ms)",
                methode, chemin,
                exchange.getResponse().getStatusCode(),
                System.currentTimeMillis() - debut));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
