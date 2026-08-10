package com.situ.kaoyanmax;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 考研辅助学习平台主启动类。
 * <p>
 * 位于 kaoyan-admin 模块根包 com.situ.kaoyanmax，默认扫描该包下全部子包
 * （含 kaoyan-api 的 service/mapper/controller/config/security 与 kaoyan-admin 的 controller）。
 */
@SpringBootApplication(scanBasePackages = "com.situ.kaoyanmax")
@MapperScan("com.situ.kaoyanmax.**.mapper")
@EnableScheduling
public class KaoyanApplication {

    public static void main(String[] args) {
        SpringApplication.run(KaoyanApplication.class, args);
    }
}
