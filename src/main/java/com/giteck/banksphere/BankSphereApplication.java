package com.giteck.banksphere;

import com.giteck.banksphere.config.BusinessProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableJpaAuditing
@EnableAsync
@EnableConfigurationProperties(BusinessProperties.class)
public class BankSphereApplication {
    public static void main(String[] args) {
        SpringApplication.run(BankSphereApplication.class, args);
    }
}
