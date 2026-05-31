package com.carfilm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CarFilmApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarFilmApplication.class, args);
        System.out.println("===========================================");
        System.out.println("  汽车改色膜服务启动成功!");
        System.out.println("  http://localhost:8080");
        System.out.println("===========================================");
    }
}
