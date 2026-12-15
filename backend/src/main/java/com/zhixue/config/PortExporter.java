package com.zhixue.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 后端启动后把实际监听端口写入 {@code target/running.port}，
 * 供前端 Vite 开发服务器动态发现后端端口（配合 {@code server.port=${SERVER_PORT:0}} 随机分配端口）。
 */
@Component
public class PortExporter {

    private static final Logger log = LoggerFactory.getLogger(PortExporter.class);

    @EventListener
    public void onWebServerInitialized(WebServerInitializedEvent event) {
        int port = event.getWebServer().getPort();
        try {
            Path file = Paths.get("target", "running.port");
            Files.createDirectories(file.getParent());
            Files.writeString(file, String.valueOf(port));
            log.info("[端口] 后端已启动于端口 {}，端口已写入 {}", port, file.toAbsolutePath());
        } catch (Exception e) {
            log.warn("[端口] 写入端口文件失败（不影响启动）: {}", e.getMessage());
        }
    }
}
