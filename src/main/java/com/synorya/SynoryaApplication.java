package com.synorya;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaAuditing
@EntityScan("com.synorya.model")
@EnableJpaRepositories("com.synorya.repository")
public class SynoryaApplication {
    public static void main(String[] args) {
        SpringApplication.run(SynoryaApplication.class, args);
    }
}
