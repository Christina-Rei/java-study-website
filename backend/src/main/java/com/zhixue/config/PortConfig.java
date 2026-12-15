package com.zhixue.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.server.ConfigurableServletWebServerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.ServerSocket;

/**
 * 端口自动分配：从 {@code server.port} 配置的基础端口（默认 8080）开始，
 * 若被占用则递增寻找第一个空闲端口并写入 factory，避免固定端口冲突。
 * 实际端口再由 {@link PortExporter} 写入 target/running.port 供前端发现。
 */
@Component
public class PortConfig implements WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> {

    private static final Logger log = LoggerFactory.getLogger(PortConfig.class);

    private final Environment environment;

    public PortConfig(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void customize(ConfigurableServletWebServerFactory factory) {
        int base = environment.getProperty("server.port", Integer.class, 8080);
        int port = findFreePort(base);
        if (port != base) {
            log.info("[端口] 基础端口 {} 被占用，自动改用空闲端口 {}", base, port);
            factory.setPort(port);
        }
    }

    /** 从 start 开始逐个探测，返回第一个空闲端口；连续 100 个都不可用则返回 0（系统随机分配） */
    private int findFreePort(int start) {
        for (int port = start; port < start + 100; port++) {
            if (isPortFree(port)) {
                return port;
            }
        }
        return 0;
    }

    private boolean isPortFree(int port) {
        try (ServerSocket socket = new ServerSocket(port)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
