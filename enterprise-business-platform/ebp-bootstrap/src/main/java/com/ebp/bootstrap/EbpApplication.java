package com.ebp.bootstrap;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.ebp")
@MapperScan(basePackages = "com.ebp", annotationClass = Mapper.class)
public class EbpApplication {

    public static void main(String[] args) {
        SpringApplication.run(EbpApplication.class, args);
    }
}
