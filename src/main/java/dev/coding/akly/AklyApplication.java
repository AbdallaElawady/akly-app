package dev.coding.akly;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class AklyApplication {

    public static void main(String[] args) {
        SpringApplication.run(AklyApplication.class, args);
    }
}