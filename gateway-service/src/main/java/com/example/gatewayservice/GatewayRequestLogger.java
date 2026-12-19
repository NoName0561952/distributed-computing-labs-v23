package com.example.gatewayservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class GatewayRequestLogger implements GlobalFilter {
    private static final Logger log = LoggerFactory.getLogger(GatewayRequestLogger.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return Mono.defer(() -> {
            var request = exchange.getRequest();
            log.info("Шлюз направляет запрос {} {}", request.getMethod(), request.getPath());
            return chain.filter(exchange);
        });
    }
}
