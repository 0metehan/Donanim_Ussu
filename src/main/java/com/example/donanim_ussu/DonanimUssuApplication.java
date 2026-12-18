package com.example.donanim_ussu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DonanimUssuApplication {

    public static void main(String[] args) {
        SpringApplication.run(DonanimUssuApplication.class, args);
    }

}
