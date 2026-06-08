package com.btvn.ss20ex4;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class Ss20Ex4Application {

    public static void main(String[] args) {
        SpringApplication.run(Ss20Ex4Application.class, args);
    }

}
