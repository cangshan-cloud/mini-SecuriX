package com.securix;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.securix.mapper")
public class SecurixApplication {
    public static void main(String[] args) {
        SpringApplication.run(SecurixApplication.class, args);
    }
}
