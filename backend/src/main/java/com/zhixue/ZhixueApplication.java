package com.zhixue;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * java智学 后端启动类。
 *
 * <p>职责：启动 Spring Boot 容器、扫描 MyBatis Mapper。
 * 数据库建库建表与种子数据导入由 {@link com.zhixue.init.DatabaseInitializer} 在启动时幂等完成。</p>
 */
@SpringBootApplication
@MapperScan("com.zhixue.mapper")
public class ZhixueApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZhixueApplication.class, args);
    }
}
