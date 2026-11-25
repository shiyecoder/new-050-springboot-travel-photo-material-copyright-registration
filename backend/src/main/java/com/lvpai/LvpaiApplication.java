package com.lvpai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 旅拍素材版权登记与授权系统 启动类。
 *
 * <p>通道 2：后端 8081、前端 5171（见 pipeline/RUN_PROMPT.md 通道表）。
 */
@SpringBootApplication
@MapperScan("com.lvpai.mapper")
public class LvpaiApplication {

    public static void main(String[] args) {
        SpringApplication.run(LvpaiApplication.class, args);
    }
}
