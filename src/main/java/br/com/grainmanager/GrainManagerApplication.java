package br.com.grainmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class GrainManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(GrainManagerApplication.class, args);
    }
}
