package com.mtgr.pollreactivebackend.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Configuration
public class DebugFilter implements WebFilter {

    private static final Logger log = LoggerFactory.getLogger(DebugFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        log.info("## Headers: {}", exchange.getRequest().getHeaders());
        return chain.filter(exchange);
    }
}
