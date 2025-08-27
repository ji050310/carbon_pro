package com.carbon.gate.config;

import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayFlowRule;
import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayRuleManager;
import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.GatewayCallbackManager;
import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.DefaultBlockRequestHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.annotation.PostConstruct;
import java.util.HashSet;
import java.util.Set;

/**
 * Sentinel Gateway 配置类
 * 注意：不再手动创建SentinelGatewayFilter和SentinelGatewayBlockExceptionHandler Bean
 * 让 Spring Cloud Alibaba Sentinel 自动配置处理
 */
@Configuration
public class SentinelGatewayConfig {

    /**
     * 初始化网关限流规则和自定义处理器
     */
    @PostConstruct
    public void doInit() {
        initGatewayRules();
        initBlockHandler();
    }

    /**
     * 初始化网关限流规则
     */
    private void initGatewayRules() {
        Set<GatewayFlowRule> rules = new HashSet<>();

        // 认证服务限流规则
        rules.add(new GatewayFlowRule("authCenter")
                .setCount(100)
                .setIntervalSec(1));

        // 系统服务限流规则
        rules.add(new GatewayFlowRule("system")
                .setCount(50)
                .setIntervalSec(1));

        // 资产服务限流规则
        rules.add(new GatewayFlowRule("assets")
                .setCount(80)
                .setIntervalSec(1));

        // 交易服务限流规则
        rules.add(new GatewayFlowRule("trade")
                .setCount(60)
                .setIntervalSec(1));

        // 加载规则
        GatewayRuleManager.loadRules(rules);
    }

    /**
     * 初始化自定义的限流处理器
     */
    private void initBlockHandler() {
        GatewayCallbackManager.setBlockHandler(new DefaultBlockRequestHandler() {
            @Override
            public Mono<ServerResponse> handleRequest(ServerWebExchange exchange, Throwable ex) {
                return ServerResponse.ok()
                    .bodyValue("{\"code\":429,\"message\":\"请求过于频繁，请稍后重试\"}");
            }
        });
    }
}
