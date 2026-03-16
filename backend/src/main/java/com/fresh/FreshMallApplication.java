package com.fresh;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.fresh.mapper")
public class FreshMallApplication {
    public static void main(String[] args) {
        SpringApplication.run(FreshMallApplication.class, args);
    }
}
