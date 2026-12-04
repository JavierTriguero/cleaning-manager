package com.cleaningmanager;

import com.cleaningmanager.config.CorsProperties;
import com.cleaningmanager.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

// Los records de configuracion no llevan @Component, asi que se registran aqui.
@SpringBootApplication
@EnableConfigurationProperties({JwtProperties.class, CorsProperties.class})
public class CleaningManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CleaningManagerApplication.class, args);
    }
}
