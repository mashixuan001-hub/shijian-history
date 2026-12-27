package com.history.evidence;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.history.evidence.mapper")
public class EvidenceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EvidenceApplication.class, args);
        System.out.println("===================");
        System.out.println("历史考据平台后端启动成功: http://localhost:8080");
        System.out.println("===================");
    }
}
